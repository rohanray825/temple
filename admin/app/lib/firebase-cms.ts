import {
  collection,
  doc,
  type DocumentData,
  addDoc,
  getDocs,
  setDoc,
  deleteDoc,
  getDoc,
  orderBy,
  query
} from "firebase/firestore";
import { deleteObject, getDownloadURL, ref, uploadBytes } from "firebase/storage";
import {
  BlogRecord,
  CMSState,
  CommentRecord,
  DarshanRecord,
  DonationConfig,
  EventRecord,
  MediaRecord,
  TempleConfig,
  initialCMSState
} from "./cms";
import { getFirebaseServices } from "./firebase";

const APP_CONFIG_COLLECTION = "appConfig";
const CONTACT_DOC_ID = "contact";
const DONATION_DOC_ID = "donations";
const NOTIFICATION_QUEUE_COLLECTION = "notificationQueue";

export async function loadCMSState(): Promise<CMSState> {
  const { firestore } = getFirebaseServices();

  const [
    darshansSnapshot,
    eventsSnapshot,
    videosSnapshot,
    lecturesSnapshot,
    blogsSnapshot,
    commentsSnapshot,
    contactSnapshot,
    donationSnapshot
  ] = await Promise.all([
    getDocs(query(collection(firestore, "darshans"), orderBy("date", "desc"))),
    getDocs(query(collection(firestore, "events"), orderBy("eventDateTime", "asc"))),
    getDocs(query(collection(firestore, "videos"), orderBy("publishedAt", "desc"))),
    getDocs(query(collection(firestore, "lectures"), orderBy("publishedAt", "desc"))),
    getDocs(query(collection(firestore, "blogs"), orderBy("publishedAt", "desc"))),
    getDocs(query(collection(firestore, "blogComments"), orderBy("createdAt", "desc"))),
    getDoc(doc(firestore, APP_CONFIG_COLLECTION, CONTACT_DOC_ID)),
    getDoc(doc(firestore, APP_CONFIG_COLLECTION, DONATION_DOC_ID))
  ]);

  return {
    darshans: mapCollection<DarshanRecord>(darshansSnapshot, initialCMSState.darshans),
    events: mapCollection<EventRecord>(eventsSnapshot, initialCMSState.events),
    videos: mapCollection<MediaRecord>(videosSnapshot, initialCMSState.videos),
    lectures: mapCollection<MediaRecord>(lecturesSnapshot, initialCMSState.lectures),
    blogs: mapCollection<BlogRecord>(blogsSnapshot, initialCMSState.blogs),
    comments: mapCollection<CommentRecord>(commentsSnapshot, initialCMSState.comments),
    templeConfig: contactSnapshot.exists()
      ? ({ ...initialCMSState.templeConfig, ...contactSnapshot.data() } as TempleConfig)
      : initialCMSState.templeConfig,
    donationConfig: donationSnapshot.exists()
      ? ({ ...initialCMSState.donationConfig, ...donationSnapshot.data() } as DonationConfig)
      : initialCMSState.donationConfig
  };
}

export async function saveDarshan(record: DarshanRecord) {
  return savePublishableDocument("darshans", record.id, record, {
    type: "darshans",
    title: "New Daily Darshan",
    body: `${record.title || "Daily Darshan"} is now available.`,
    imageUrl: record.images.find((image) => image.isFeatured)?.imageUrl ?? record.images[0]?.imageUrl ?? "",
    destination: "darshan"
  });
}

export async function deleteDarshan(id: string) {
  const { firestore } = getFirebaseServices();
  const snapshot = await getDoc(doc(firestore, "darshans", id));
  const imageUrls = snapshot.exists()
    ? extractDarshanImageUrls(snapshot.data() as Partial<DarshanRecord>)
    : [];

  await removeDocument("darshans", id);
  await deleteStorageAssets(imageUrls);
}

export async function saveEvent(record: EventRecord) {
  return savePublishableDocument("events", record.id, record, {
    type: "events",
    title: "New Temple Event",
    body: record.title,
    imageUrl: record.coverImageUrl,
    destination: "social"
  });
}

export async function deleteEvent(id: string) {
  return removeDocumentWithAssets<EventRecord>("events", id, (record) => [record.coverImageUrl]);
}

export async function saveVideo(record: MediaRecord) {
  return savePublishableDocument("videos", record.id, record, {
    type: "videos",
    title: "New Temple Video",
    body: record.title,
    imageUrl: record.thumbnailUrl,
    destination: "media"
  });
}

export async function deleteVideo(id: string) {
  return removeDocumentWithAssets<MediaRecord>("videos", id, (record) => [record.thumbnailUrl]);
}

export async function saveLecture(record: MediaRecord) {
  return savePublishableDocument("lectures", record.id, record, {
    type: "lectures",
    title: "New Daily Lecture",
    body: record.title,
    imageUrl: record.thumbnailUrl,
    destination: "media"
  });
}

export async function deleteLecture(id: string) {
  return removeDocumentWithAssets<MediaRecord>("lectures", id, (record) => [record.thumbnailUrl]);
}

export async function saveBlog(record: BlogRecord) {
  return savePublishableDocument("blogs", record.id, record, {
    type: "blogs",
    title: "New Blog Post",
    body: record.title,
    imageUrl: record.coverImageUrl,
    destination: "social"
  });
}

export async function deleteBlog(id: string) {
  return removeDocumentWithAssets<BlogRecord>("blogs", id, (record) => [record.coverImageUrl]);
}

export async function saveTempleConfig(config: TempleConfig) {
  return saveDocument(APP_CONFIG_COLLECTION, CONTACT_DOC_ID, config);
}

export async function saveDonationConfig(config: DonationConfig) {
  return saveDocument(APP_CONFIG_COLLECTION, DONATION_DOC_ID, config);
}

export async function saveComment(comment: CommentRecord) {
  return saveDocument("blogComments", comment.id, comment);
}

export async function uploadCmsImage(path: string, file: File) {
  const { storage } = getFirebaseServices();
  const storageRef = ref(storage, `${path}/${Date.now()}-${file.name}`);
  await uploadBytes(storageRef, file);
  return getDownloadURL(storageRef);
}

async function saveDocument<T extends DocumentData>(
  collectionName: string,
  id: string,
  value: T
) {
  const { firestore } = getFirebaseServices();
  await setDoc(doc(firestore, collectionName, id), value, { merge: true });
}

async function savePublishableDocument<T extends DocumentData & { published?: boolean; title?: string }>(
  collectionName: string,
  id: string,
  value: T,
  notification: {
    type: "darshans" | "events" | "videos" | "lectures" | "blogs";
    title: string;
    body: string;
    imageUrl?: string;
    destination: string;
  }
) {
  const { firestore } = getFirebaseServices();
  const documentRef = doc(firestore, collectionName, id);
  const existing = await getDoc(documentRef);
  const wasPublished = existing.exists() && existing.data()?.published === true;

  await setDoc(documentRef, value, { merge: true });

  if (!wasPublished && value.published === true) {
    await addDoc(collection(firestore, NOTIFICATION_QUEUE_COLLECTION), {
      contentId: id,
      contentType: notification.type,
      title: notification.title,
      body: notification.body,
      imageUrl: notification.imageUrl ?? "",
      destination: notification.destination,
      createdAt: Date.now(),
      processed: false
    });
  }
}

async function removeDocument(collectionName: string, id: string) {
  const { firestore } = getFirebaseServices();
  await deleteDoc(doc(firestore, collectionName, id));
}

async function removeDocumentWithAssets<T extends object>(
  collectionName: string,
  id: string,
  getAssetUrls: (record: T) => string[],
) {
  const { firestore } = getFirebaseServices();
  const snapshot = await getDoc(doc(firestore, collectionName, id));
  const assetUrls = snapshot.exists() ? getAssetUrls(snapshot.data() as T) : [];

  await removeDocument(collectionName, id);
  await deleteStorageAssets(assetUrls);
}

async function deleteStorageAssets(urls: string[]) {
  const normalized = [...new Set(urls.filter(isFirebaseStorageUrl))];
  if (normalized.length === 0) {
    return;
  }

  const { storage } = getFirebaseServices();
  await Promise.allSettled(
    normalized.map((url) => deleteObject(ref(storage, url)))
  );
}

function extractDarshanImageUrls(record: Partial<DarshanRecord>) {
  return (record.images ?? []).map((image) => image.imageUrl);
}

function isFirebaseStorageUrl(url: string | undefined) {
  if (!url) {
    return false;
  }

  return url.startsWith("gs://") || url.includes("firebasestorage.googleapis.com");
}

function mapCollection<T extends { id: string }>(
  snapshot: Awaited<ReturnType<typeof getDocs>>,
  fallback: T[]
) {
  if (snapshot.empty) {
    return fallback;
  }

  return snapshot.docs.map((item) => {
    const data = item.data() as Record<string, unknown>;
    return {
      id: item.id,
      ...data
    } as T;
  });
}
