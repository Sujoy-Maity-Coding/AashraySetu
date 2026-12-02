import {
  onDocumentCreated,
  onDocumentWritten,
} from "firebase-functions/v2/firestore";
import {onCall, HttpsError} from "firebase-functions/v2/https";
import {initializeApp} from "firebase-admin/app";
import {getAuth} from "firebase-admin/auth";
import {onSchedule} from "firebase-functions/v2/scheduler";
import * as logger from "firebase-functions/logger";
import {getMessaging} from "firebase-admin/messaging";
import {FieldValue, getFirestore} from "firebase-admin/firestore";

initializeApp();

const REGION = "us-central1";
const PRIOR_MEAN = 3.5;
const PRIOR_WEIGHT = 5;
const EMAIL_RE = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;

const round2 = (value: number): number => Math.round(value * 100) / 100;

const text = (value: unknown): string =>
  typeof value === "string" ? value.trim() : "";

const toStringList = (value: unknown): string[] =>
  Array.isArray(value) ?
    value
      .filter((item): item is string => typeof item === "string")
      .map((item) => item.trim())
      .filter((item) => item.length > 0) :
    [];

export const onReviewWritten = onDocumentWritten(
  {
    document: "Reviews/{reviewId}",
    region: REGION,
  },
  async (event) => {
    const before = event.data?.before.data();
    const after = event.data?.after.data();

    const careHomeId = (after?.careHomeId ?? before?.careHomeId) as
      | string
      | undefined;

    if (!careHomeId) return;

    const db = getFirestore();

    const reviewsSnap = await db
      .collection("Reviews")
      .where("careHomeId", "==", careHomeId)
      .get();

    const ratings = reviewsSnap.docs
      .map((doc) => doc.data().rating)
      .filter(
        (rating): rating is number =>
          Number.isInteger(rating) && rating >= 1 && rating <= 5
      );

    if (ratings.length === 0) return;

    const sum = ratings.reduce((total, rating) => total + rating, 0);
    const reviewRating = round2(
      (PRIOR_WEIGHT * PRIOR_MEAN + sum) / (PRIOR_WEIGHT + ratings.length)
    );

    const homeRef = db.collection("CareHomes").doc(careHomeId);
    const homeSnap = await homeRef.get();

    if (!homeSnap.exists) return;

    const home = homeSnap.data() ?? {};
    const inspectionScore = Number(home.inspectionScore ?? 0);
    const resolutionPercent = Number(home.complaintResolutionPercent ?? 0);

    const trustScore = round2(
      0.5 * inspectionScore +
        0.3 * reviewRating +
        0.2 * ((resolutionPercent / 100) * 5)
    );

    await homeRef.update({
      reviewRating,
      reviewCount: ratings.length,
      trustScore,
    });
  }
);

const requireSuperAdmin = async (uid: string | undefined): Promise<void> => {
  if (!uid) {
    throw new HttpsError("unauthenticated", "Please log in again.");
  }

  const snap = await getFirestore().collection("Users").doc(uid).get();
  const data = snap.data();

  const isSuperAdmin = snap.exists &&
    data?.role === "SUPER_ADMIN" &&
    data?.active !== false;

  if (!isSuperAdmin) {
    throw new HttpsError(
      "permission-denied",
      "Only a Super Admin can do this."
    );
  }
};

export const createStaffUser = onCall({region: REGION}, async (request) => {
  await requireSuperAdmin(request.auth?.uid);

  const data = (request.data ?? {}) as Record<string, unknown>;
  const role = text(data.role);
  const name = text(data.name);
  const email = text(data.email).toLowerCase();
  const password = typeof data.password === "string" ? data.password : "";

  if (role !== "HOME_ADMIN" && role !== "INSPECTOR") {
    throw new HttpsError("invalid-argument", "Unknown role.");
  }
  if (name.length < 2 || name.length > 80) {
    throw new HttpsError("invalid-argument", "Enter the person's name.");
  }
  if (!EMAIL_RE.test(email)) {
    throw new HttpsError("invalid-argument", "Enter a valid email address.");
  }
  if (password.length < 8 || password.length > 64) {
    throw new HttpsError(
      "invalid-argument",
      "Password must be 8 to 64 characters."
    );
  }

  const homeIds = role === "HOME_ADMIN" ?
    [text(data.careHomeId)] :
    toStringList(data.assignedHomeIds);

  if (role === "HOME_ADMIN" && !homeIds[0]) {
    throw new HttpsError("invalid-argument", "Select the care home.");
  }

  const db = getFirestore();

  for (const homeId of homeIds) {
    const home = await db.collection("CareHomes").doc(homeId).get();
    if (!home.exists) {
      throw new HttpsError("not-found", "Care home not found: " + homeId);
    }
  }

  let uid: string;

  try {
    const user = await getAuth().createUser({
      email,
      password,
      displayName: name,
    });
    uid = user.uid;
  } catch (error) {
    const code = (error as {code?: string}).code;
    if (code === "auth/email-already-exists") {
      throw new HttpsError(
        "already-exists",
        "An account with this email already exists."
      );
    }
    throw new HttpsError("internal", "Could not create the account.");
  }

  const profile: Record<string, unknown> = {
    uid,
    name,
    email,
    role,
    active: true,
    createdAt: Date.now(),
  };

  if (role === "HOME_ADMIN") {
    profile.careHomeId = homeIds[0];
  } else {
    profile.assignedHomeIds = homeIds;
  }

  try {
    await db.collection("Users").doc(uid).set(profile);
  } catch {
    await getAuth().deleteUser(uid);
    throw new HttpsError("internal", "Could not save the profile. Try again.");
  }

  return {uid};
});

export const setStaffActive = onCall({region: REGION}, async (request) => {
  await requireSuperAdmin(request.auth?.uid);

  const data = (request.data ?? {}) as Record<string, unknown>;
  const targetUid = text(data.uid);
  const active = data.active === true;

  if (!targetUid) {
    throw new HttpsError("invalid-argument", "Missing account id.");
  }
  if (targetUid === request.auth?.uid) {
    throw new HttpsError(
      "failed-precondition",
      "You cannot change your own account."
    );
  }

  const ref = getFirestore().collection("Users").doc(targetUid);
  const snap = await ref.get();

  if (!snap.exists) {
    throw new HttpsError("not-found", "Account not found.");
  }

  const role = snap.data()?.role;

  if (role !== "HOME_ADMIN" && role !== "INSPECTOR") {
    throw new HttpsError(
      "permission-denied",
      "Only staff accounts can be changed."
    );
  }

  await getAuth().updateUser(targetUid, {disabled: !active});

  if (!active) {
    await getAuth().revokeRefreshTokens(targetUid);
  }

  await ref.update({active});

  return {uid: targetUid, active};
});


export const onRoomWritten = onDocumentWritten(
  {
    document: "CareHomes/{homeId}/Rooms/{roomId}",
    region: REGION,
  },
  async (event) => {
    const homeId = event.params.homeId;
    const db = getFirestore();
    const homeRef = db.collection("CareHomes").doc(homeId);

    const roomsSnap = await homeRef.collection("Rooms").get();

    let totalBeds = 0;
    let availableBeds = 0;

    roomsSnap.docs.forEach((doc) => {
      const room = doc.data();
      const capacity = Number(room.capacity ?? 0);
      const occupied = Number(room.occupied ?? 0);

      totalBeds += capacity;
      availableBeds += Math.max(0, capacity - occupied);
    });

    const homeSnap = await homeRef.get();

    if (!homeSnap.exists) return;

    await homeRef.update({totalBeds, availableBeds});
  }
);

const CATEGORY_TITLES: Record<string, string> = {
  HYGIENE: "Hygiene",
  FOOD: "Food",
  MEDICAL: "Medical care",
  SAFETY: "Safety",
  WELLBEING: "Resident wellbeing",
  STAFF: "Staff behaviour",
  RECORDS: "Records",
};

const LOW_SCORE = 2;
const DAY_MS = 86400000;

export const onInspectionCreated = onDocumentCreated(
  {
    document: "Inspections/{inspectionId}",
    region: REGION,
  },
  async (event) => {
    const inspection = event.data?.data();
    const careHomeId = inspection?.careHomeId as string | undefined;

    if (!careHomeId) return;

    const db = getFirestore();
    const homeRef = db.collection("CareHomes").doc(careHomeId);
    const homeSnap = await homeRef.get();

    if (!homeSnap.exists) return;

    // 1. Corrective actions for every area scored 2 or below.
    const scores = (inspection?.scores ?? {}) as Record<string, number>;
    const comments = (inspection?.comments ?? {}) as Record<string, string>;
    const submittedAt = Number(inspection?.submittedAt ?? Date.now());
    const inspectionId = event.params.inspectionId;

    for (const code of Object.keys(CATEGORY_TITLES)) {
      const score = Number(scores[code]);

      if (!Number.isInteger(score) || score > LOW_SCORE) continue;

      const ref = db
        .collection("CorrectiveActions")
        .doc(`${inspectionId}_${code}`);

      const existing = await ref.get();

      if (existing.exists) continue;

      const comment = String(comments[code] ?? "").trim();

      await ref.set({
        careHomeId,
        careHomeName: String(inspection?.careHomeName ?? ""),
        inspectionId,
        category: code,
        categoryTitle: CATEGORY_TITLES[code],
        score,
        issue: comment || `Scored ${score} out of 5.`,
        status: "OPEN",
        createdByName: String(inspection?.inspectorName ?? "Inspector"),
        createdAt: submittedAt,
        deadlineAt: submittedAt + 7 * DAY_MS,
        homeResponse: "",
        respondedAt: 0,
        inspectorNote: "",
        verifiedAt: 0,
        updatedAt: submittedAt,
      });
    }

    // 2. Inspection score from the last 4 inspections, and the Trust Score.
    const snap = await db
      .collection("Inspections")
      .where("careHomeId", "==", careHomeId)
      .get();

    const recent = snap.docs
      .map((doc) => ({
        total: Number(doc.data().totalScore),
        at: Number(doc.data().submittedAt),
      }))
      .filter((item) => Number.isFinite(item.total) && Number.isFinite(item.at))
      .sort((a, b) => b.at - a.at)
      .slice(0, 4);

    if (recent.length === 0) return;

    // Newest inspection counts most: weights 4, 3, 2, 1.
    const weights = [4, 3, 2, 1];
    let weightedSum = 0;
    let weightTotal = 0;

    recent.forEach((item, index) => {
      weightedSum += item.total * weights[index];
      weightTotal += weights[index];
    });

    const inspectionScore = round2(weightedSum / weightTotal);
    const lastInspectionAt = recent[0].at;

    const home = homeSnap.data() ?? {};
    const reviewRating = Number(home.reviewRating ?? 0);
    const resolutionPercent = Number(home.complaintResolutionPercent ?? 0);

    const trustScore = round2(
      0.5 * inspectionScore +
        0.3 * reviewRating +
        0.2 * ((resolutionPercent / 100) * 5)
    );

    await homeRef.update({inspectionScore, lastInspectionAt, trustScore});
  }
);
const REMINDER_MINUTES = 30;

export const sendMeetingReminders = onSchedule(
  {
    schedule: "every 1 minutes",
    timeZone: "Asia/Kolkata",
    region: REGION,
  },
  async () => {
    const db = getFirestore();
    const now = Date.now();
    const windowEnd = now + REMINDER_MINUTES * 60 * 1000;

    const snap = await db
      .collection("AdmissionEnquiries")
      .where("meetingAt", ">", now)
      .where("meetingAt", "<=", windowEnd)
      .get();

    for (const doc of snap.docs) {
      const enquiry = doc.data();

      if (enquiry.status !== "MEETING_SCHEDULED") continue;
      if (enquiry.reminderForMeetingAt === enquiry.meetingAt) continue;

      const familyUid = String(enquiry.familyUid ?? "");
      if (!familyUid) continue;

      const userRef = db.collection("Users").doc(familyUid);
      const userSnap = await userRef.get();
      const token = userSnap.data()?.fcmToken as string | undefined;

      if (!token) continue;

      const meetingAt = Number(enquiry.meetingAt);
      const minutes = Math.max(1, Math.round((meetingAt - now) / 60000));
      const time = new Date(meetingAt).toLocaleTimeString("en-IN", {
        hour: "numeric",
        minute: "2-digit",
        timeZone: "Asia/Kolkata",
      });
      const homeName = String(enquiry.careHomeName ?? "the care home");

      try {
        await getMessaging().send({
          token,
          data: {
            type: "MEETING_REMINDER",
            uid: familyUid,
            title: "Meeting reminder",
            body: `Your meeting at ${homeName} is at ${time}, ` +
              `in about ${minutes} minutes. Please carry ID and ` +
              "medical papers.",
          },
          android: {priority: "high"},
        });

        await doc.ref.update({reminderForMeetingAt: meetingAt});
      } catch (error) {
        const code = (error as {code?: string}).code;

        if (code === "messaging/registration-token-not-registered") {
          await userRef.update({fcmToken: FieldValue.delete()});
        } else {
          logger.warn("Reminder failed for " + doc.id, error);
        }
      }
    }
  }
);
