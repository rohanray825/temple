"use client";

import type {
  ChangeEvent,
  ComponentProps,
  Dispatch,
  ReactNode,
  SetStateAction
} from "react";
import { useEffect, useMemo, useState } from "react";
import {
  onAuthStateChanged,
  signInWithEmailAndPassword,
  signOut,
  type User
} from "firebase/auth";
import {
  type BlogRecord,
  type CMSSection,
  type CMSState,
  type DarshanImage,
  type DarshanRecord,
  type EventRecord,
  type MediaRecord,
  createBlankBlog,
  createBlankDarshan,
  createBlankEvent,
  createBlankMedia,
  initialCMSState,
  sectionMeta
} from "../lib/cms";
import {
  deleteBlog,
  deleteDarshan,
  deleteEvent,
  deleteLecture,
  deleteVideo,
  loadCMSState,
  saveBlog,
  saveComment,
  saveDarshan,
  saveDonationConfig,
  saveEvent,
  saveLecture,
  saveTempleConfig,
  saveVideo,
  uploadCmsImage
} from "../lib/firebase-cms";
import { getFirebaseServices } from "../lib/firebase";

type SelectionState = {
  darshanId: string;
  eventId: string;
  videoId: string;
  lectureId: string;
  blogId: string;
};

const initialSelection: SelectionState = {
  darshanId: initialCMSState.darshans[0]?.id ?? "",
  eventId: initialCMSState.events[0]?.id ?? "",
  videoId: initialCMSState.videos[0]?.id ?? "",
  lectureId: initialCMSState.lectures[0]?.id ?? "",
  blogId: initialCMSState.blogs[0]?.id ?? ""
};

export function FirebaseAdminConsole() {
  const [user, setUser] = useState<User | null>(null);
  const [cmsState, setCmsState] = useState<CMSState>(initialCMSState);
  const [selection, setSelection] = useState<SelectionState>(initialSelection);
  const [activeSection, setActiveSection] = useState<CMSSection>("dashboard");
  const [authEmail, setAuthEmail] = useState("");
  const [authPassword, setAuthPassword] = useState("");
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState("Connect Firebase to begin.");
  const [error, setError] = useState("");
  const [pendingUploads, setPendingUploads] = useState<Record<string, boolean>>({});
  const [successPopupMessage, setSuccessPopupMessage] = useState<string | null>(null);

  useEffect(() => {
    try {
      const { auth } = getFirebaseServices();
      return onAuthStateChanged(auth, async (nextUser) => {
        setUser(nextUser);
        setError("");

        if (!nextUser) {
          setLoading(false);
          return;
        }

        setLoading(true);
        try {
          const nextState = await loadCMSState();
          setCmsState(nextState);
          setSelection({
            darshanId: nextState.darshans[0]?.id ?? "",
            eventId: nextState.events[0]?.id ?? "",
            videoId: nextState.videos[0]?.id ?? "",
            lectureId: nextState.lectures[0]?.id ?? "",
            blogId: nextState.blogs[0]?.id ?? ""
          });
          setMessage("Loaded content from Firebase.");
        } catch (loadError) {
          setError(getErrorMessage(loadError));
        } finally {
          setLoading(false);
        }
      });
    } catch (serviceError) {
      setError(getErrorMessage(serviceError));
      setLoading(false);
      return () => undefined;
    }
  }, []);

  useEffect(() => {
    if (!successPopupMessage) {
      return () => undefined;
    }

    const timer = window.setTimeout(() => {
      setSuccessPopupMessage(null);
    }, 2600);

    return () => window.clearTimeout(timer);
  }, [successPopupMessage]);

  const stats = useMemo(
    () => ({
      featuredDarshan: cmsState.darshans.filter((item) => item.published).slice(0, 1).length,
      publishedEvents: cmsState.events.filter((item) => item.published).slice(0, 3).length,
      latestMedia:
        cmsState.lectures.filter((item) => item.published).slice(0, 1).length ||
        cmsState.videos.filter((item) => item.published).slice(0, 1).length,
      flaggedComments: cmsState.comments.filter((item) => item.status === "flagged").length
    }),
    [cmsState]
  );

  async function refreshFromFirebase() {
    setLoading(true);
    setError("");
    try {
      const nextState = await loadCMSState();
      setCmsState(nextState);
      setMessage("Refreshed from Firebase.");
    } catch (refreshError) {
      setError(getErrorMessage(refreshError));
    } finally {
      setLoading(false);
    }
  }

  async function handleLogin() {
    setLoading(true);
    setError("");
    try {
      const { auth } = getFirebaseServices();
      await signInWithEmailAndPassword(auth, authEmail.trim(), authPassword);
      setMessage("Signed in as admin.");
    } catch (loginError) {
      setError(getErrorMessage(loginError));
      setLoading(false);
    }
  }

  async function handleSignOut() {
    const { auth } = getFirebaseServices();
    await signOut(auth);
    setMessage("Signed out.");
  }

  async function uploadAndSet(
    path: string,
    file: File,
    uploadKey: string,
    setter: (url: string) => void
  ) {
    setPendingUploads((current) => ({ ...current, [uploadKey]: true }));
    setError("");
    try {
      const url = await uploadCmsImage(path, file);
      setter(url);
      setMessage("Image uploaded to Firebase Storage.");
    } catch (uploadError) {
      setError(getErrorMessage(uploadError));
    } finally {
      setPendingUploads((current) => {
        const next = { ...current };
        delete next[uploadKey];
        return next;
      });
    }
  }

  function hasPendingUploads(prefix: string) {
    return Object.keys(pendingUploads).some((key) => key.startsWith(prefix));
  }

  function isUploadPending(uploadKey: string) {
    return pendingUploads[uploadKey] === true;
  }

  if (loading && !user) {
    return <CenteredState title="Loading admin console" body="Checking Firebase admin session..." />;
  }

  if (!user) {
    return (
      <main className="admin-shell">
        <section className="workspace" style={{ gridColumn: "1 / -1" }}>
          <div className="hero-panel">
            <div>
              <p className="eyebrow">Admin access</p>
              <h3>Firebase-authenticated CMS login</h3>
              <p>
                Enable Email/Password in Firebase Authentication and create staff
                accounts for temple operators.
              </p>
            </div>
          </div>

          <section className="editor-panel editor-stack" style={{ maxWidth: 520 }}>
            <Field label="Admin email">
              <input
                className="field-input"
                type="email"
                value={authEmail}
                onChange={(event) => setAuthEmail(event.target.value)}
              />
            </Field>
            <Field label="Password">
              <input
                className="field-input"
                type="password"
                value={authPassword}
                onChange={(event) => setAuthPassword(event.target.value)}
              />
            </Field>
            <button type="button" className="primary-button" onClick={handleLogin}>
              Sign in to CMS
            </button>
            {error ? <p className="moderation-item__text">{error}</p> : null}
          </section>
        </section>
      </main>
    );
  }

  const currentDarshan =
    cmsState.darshans.find((item) => item.id === selection.darshanId) ?? cmsState.darshans[0];
  const currentEvent =
    cmsState.events.find((item) => item.id === selection.eventId) ?? cmsState.events[0];
  const currentVideo =
    cmsState.videos.find((item) => item.id === selection.videoId) ?? cmsState.videos[0];
  const currentLecture =
    cmsState.lectures.find((item) => item.id === selection.lectureId) ?? cmsState.lectures[0];
  const currentBlog =
    cmsState.blogs.find((item) => item.id === selection.blogId) ?? cmsState.blogs[0];
  const darshanSaveDisabled = currentDarshan
    ? hasPendingUploads(`darshans:${currentDarshan.id}:`)
    : false;
  const eventSaveDisabled = currentEvent ? hasPendingUploads(`events:${currentEvent.id}:`) : false;
  const videoSaveDisabled = currentVideo ? hasPendingUploads(`videos:${currentVideo.id}:`) : false;
  const lectureSaveDisabled = currentLecture
    ? hasPendingUploads(`lectures:${currentLecture.id}:`)
    : false;
  const blogSaveDisabled = currentBlog ? hasPendingUploads(`blogs:${currentBlog.id}:`) : false;

  return (
    <main className="admin-shell">
      <aside className="sidebar">
        <div className="brand-panel">
          <span className="brand-badge">Firebase CMS</span>
          <h1>Sri Gokul Dham</h1>
          <p>{user.email}</p>
        </div>

        <nav className="section-nav" aria-label="CMS sections">
          {sectionMeta.map((section) => (
            <button
              key={section.id}
              type="button"
              className={`section-nav__item ${activeSection === section.id ? "is-active" : ""}`}
              onClick={() => setActiveSection(section.id)}
            >
              <span>{section.label}</span>
              <small>{section.eyebrow}</small>
            </button>
          ))}
        </nav>

        <section className="sidebar-card">
          <p className="eyebrow">Home slider health</p>
          <ul className="metric-list">
            <li>
              <span>Featured darshan</span>
              <strong>{stats.featuredDarshan}/1</strong>
            </li>
            <li>
              <span>Upcoming events</span>
              <strong>{stats.publishedEvents}/3</strong>
            </li>
            <li>
              <span>Lecture or video</span>
              <strong>{stats.latestMedia}/1</strong>
            </li>
            <li>
              <span>Flagged comments</span>
              <strong>{stats.flaggedComments}</strong>
            </li>
          </ul>
        </section>
      </aside>

      <section className="workspace">
        <header className="workspace-header">
          <div>
            <p className="eyebrow">
              {sectionMeta.find((item) => item.id === activeSection)?.eyebrow}
            </p>
            <h2>{sectionMeta.find((item) => item.id === activeSection)?.label}</h2>
            <p className="workspace-header__description">
              {sectionMeta.find((item) => item.id === activeSection)?.description}
            </p>
          </div>
          <div className="workspace-header__meta">
            <span className="status-pill">{loading ? "Working..." : message}</span>
            <button type="button" className="ghost-button" onClick={refreshFromFirebase}>
              Refresh
            </button>
            <button type="button" className="ghost-button" onClick={handleSignOut}>
              Sign out
            </button>
          </div>
        </header>

        {error ? <section className="callout-card">{error}</section> : null}

        {activeSection === "dashboard" ? <DashboardSummary cmsState={cmsState} /> : null}

        {activeSection === "darshans" ? (
          cmsState.darshans.length === 0 ? (
            <EmptyCollectionState
              title="Daily Darshans"
              message="No darshans yet. Create one to start managing today's darshan."
              onCreate={() => {
                const next = createBlankDarshan();
                setCmsState((current) => ({ ...current, darshans: [next, ...current.darshans] }));
                setSelection((current) => ({ ...current, darshanId: next.id }));
              }}
            />
          ) : (
          <section className="editor-layout">
            <CollectionList
              title="Daily Darshans"
              items={cmsState.darshans}
              selectedId={currentDarshan?.id}
              getLabel={(item) => item.title}
              getMeta={(item) => `${item.date} - ${item.images.length} images`}
              onSelect={(id) => setSelection((current) => ({ ...current, darshanId: id }))}
              onCreate={() => {
                const next = createBlankDarshan();
                setCmsState((current) => ({ ...current, darshans: [next, ...current.darshans] }));
                setSelection((current) => ({ ...current, darshanId: next.id }));
              }}
              onDelete={async () => {
                if (!currentDarshan) return;
                await deleteDarshan(currentDarshan.id);
                const remaining = cmsState.darshans.filter((item) => item.id !== currentDarshan.id);
                setCmsState((current) => ({
                  ...current,
                  darshans: remaining
                }));
                setSelection((current) => ({
                  ...current,
                  darshanId: remaining[0]?.id ?? ""
                }));
                setMessage("Darshan deleted from Firestore and Firebase Storage.");
              }}
              emptyMessage="No darshans yet. Create one to start managing today's darshan."
            />
            <section className="editor-panel editor-stack">
              {currentDarshan ? (
                <>
                  <InputField
                    label="Title"
                    value={currentDarshan.title}
                    onChange={(value) => updateDarshan(setCmsState, currentDarshan.id, { title: value })}
                  />
                  <div className="field-grid">
                    <Field label="Date">
                      <input
                        className="field-input"
                        type="date"
                        value={currentDarshan.date}
                        onChange={(event) =>
                          updateDarshan(setCmsState, currentDarshan.id, { date: event.target.value })
                        }
                      />
                    </Field>
                    <Field label="Published">
                      <ToggleButton
                        checked={currentDarshan.published}
                        onChange={(next) =>
                          updateDarshan(setCmsState, currentDarshan.id, { published: next })
                        }
                      />
                    </Field>
                  </div>
                  <TextAreaField
                    label="Description"
                    value={currentDarshan.description}
                    onChange={(value) =>
                      updateDarshan(setCmsState, currentDarshan.id, { description: value })
                    }
                    rows={4}
                  />

                  {currentDarshan.images.map((image) => (
                    <article key={image.id} className="image-row">
                      {(() => {
                        const uploadKey = `darshans:${currentDarshan.id}:${image.id}`;
                        const uploading = isUploadPending(uploadKey);

                        return (
                          <>
                      <div className="image-row__header">
                        <strong>{image.isFeatured ? "Featured image" : "Gallery image"}</strong>
                        <div className="image-row__actions">
                          <button
                            type="button"
                            className="ghost-button"
                            disabled={uploading}
                            onClick={() =>
                              setFeaturedDarshanImage(setCmsState, currentDarshan.id, image.id)
                            }
                          >
                            {image.isFeatured ? "Featured" : "Mark featured"}
                          </button>
                          <UploadButton
                            label="Upload"
                            uploading={uploading}
                            onChange={(event) =>
                              onFileSelected(event, (file) =>
                                uploadAndSet(
                                  `darshans/${currentDarshan.id}`,
                                  file,
                                  uploadKey,
                                  (url) =>
                                    updateDarshanImage(
                                      setCmsState,
                                      currentDarshan.id,
                                      image.id,
                                      { imageUrl: url }
                                    )
                                )
                              )
                            }
                          />
                        </div>
                      </div>
                      <UploadHelper
                        uploading={uploading}
                        message="Uploading image and waiting for the Firebase URL..."
                      />
                      <InputField
                        label="Image URL"
                        value={image.imageUrl}
                        onChange={(value) =>
                          updateDarshanImage(setCmsState, currentDarshan.id, image.id, {
                            imageUrl: value
                          })
                        }
                      />
                      <InputField
                        label="Caption"
                        value={image.caption}
                        onChange={(value) =>
                          updateDarshanImage(setCmsState, currentDarshan.id, image.id, {
                            caption: value
                          })
                        }
                      />
                    </>
                        );
                      })()}
                    </article>
                  ))}

                  <div className="workspace-header__meta">
                    <button
                      type="button"
                      className="ghost-button"
                      onClick={() => addDarshanImage(setCmsState, currentDarshan.id)}
                    >
                      Add image
                    </button>
                    <button
                      type="button"
                      className="primary-button"
                      disabled={darshanSaveDisabled}
                      onClick={async () => {
                        await saveDarshan(currentDarshan);
                        setMessage("Darshan saved to Firestore.");
                        setSuccessPopupMessage("Today's darshan saved.");
                      }}
                    >
                      {darshanSaveDisabled ? "Waiting for image URL..." : "Save darshan"}
                    </button>
                  </div>
                </>
              ) : (
                <EmptyEditorState message="No darshan selected. Create a new darshan to begin." />
              )}
            </section>
          </section>
          )
        ) : null}

        {activeSection === "events" ? (
          cmsState.events.length === 0 ? (
            <EmptyCollectionState
              title="Events"
              message="No events yet. Create one to prepare upcoming temple events."
              onCreate={() => {
                const next = createBlankEvent();
                setCmsState((current) => ({ ...current, events: [next, ...current.events] }));
                setSelection((current) => ({ ...current, eventId: next.id }));
              }}
            />
          ) : (
          <RecordEditorLayout
            title="Events"
            items={cmsState.events}
            selectedId={currentEvent?.id}
            getLabel={(item) => item.title}
            getMeta={(item) => `${item.eventDateTime} - ${item.venue}`}
            onSelect={(id) => setSelection((current) => ({ ...current, eventId: id }))}
            onCreate={() => {
              const next = createBlankEvent();
              setCmsState((current) => ({ ...current, events: [next, ...current.events] }));
              setSelection((current) => ({ ...current, eventId: next.id }));
            }}
            onDelete={async () => {
              if (!currentEvent) return;
              await deleteEvent(currentEvent.id);
              const remaining = cmsState.events.filter((item) => item.id !== currentEvent.id);
              setCmsState((current) => ({
                ...current,
                events: remaining
              }));
              setSelection((current) => ({
                ...current,
                eventId: remaining[0]?.id ?? ""
              }));
              setMessage("Event deleted from Firestore and linked Firebase Storage assets.");
            }}
            emptyMessage="No events yet. Create one to prepare upcoming temple events."
          >
            {currentEvent ? (
              <>
                <InputField
                  label="Title"
                  value={currentEvent.title}
                  onChange={(value) =>
                    updateListRecord(setCmsState, "events", currentEvent.id, { title: value })
                  }
                />
                <div className="field-grid">
                  <Field label="Event date and time">
                    <input
                      className="field-input"
                      type="datetime-local"
                      value={currentEvent.eventDateTime}
                      onChange={(event) =>
                        updateListRecord(setCmsState, "events", currentEvent.id, {
                          eventDateTime: event.target.value
                        })
                      }
                    />
                  </Field>
                  <InputField
                    label="Venue"
                    value={currentEvent.venue}
                    onChange={(value) =>
                      updateListRecord(setCmsState, "events", currentEvent.id, { venue: value })
                    }
                  />
                </div>
                {(() => {
                  const uploadKey = `events:${currentEvent.id}:cover`;
                  const uploading = isUploadPending(uploadKey);

                  return (
                    <>
                <InputField
                  label="Cover image URL"
                  value={currentEvent.coverImageUrl}
                  onChange={(value) =>
                    updateListRecord(setCmsState, "events", currentEvent.id, {
                      coverImageUrl: value
                    })
                  }
                />
                <UploadButton
                  label="Upload cover image"
                  uploading={uploading}
                  width="fit-content"
                  onChange={(event) =>
                    onFileSelected(event, (file) =>
                      uploadAndSet(`events/${currentEvent.id}`, file, uploadKey, (url) =>
                        updateListRecord(setCmsState, "events", currentEvent.id, {
                          coverImageUrl: url
                        })
                      )
                    )
                  }
                />
                <UploadHelper
                  uploading={uploading}
                  message="Uploading cover image and waiting for the Firebase URL..."
                />
                <TextAreaField
                  label="Description"
                  value={currentEvent.description}
                  onChange={(value) =>
                    updateListRecord(setCmsState, "events", currentEvent.id, {
                      description: value
                    })
                  }
                  rows={5}
                />
                <div className="field-grid">
                  <Field label="Published">
                    <ToggleButton
                      checked={currentEvent.published}
                      onChange={(next) =>
                        updateListRecord(setCmsState, "events", currentEvent.id, { published: next })
                      }
                    />
                  </Field>
                  <Field label="Donation enabled">
                    <ToggleButton
                      checked={currentEvent.donationEnabled}
                      onChange={(next) =>
                        updateListRecord(setCmsState, "events", currentEvent.id, {
                          donationEnabled: next
                        })
                      }
                    />
                  </Field>
                </div>
                {currentEvent.donationEnabled ? (
                  <InputField
                    label="UPI link"
                    value={currentEvent.upiLink}
                    onChange={(value) =>
                      updateListRecord(setCmsState, "events", currentEvent.id, { upiLink: value })
                    }
                  />
                ) : null}
                <button
                  type="button"
                  className="primary-button"
                  disabled={eventSaveDisabled}
                  onClick={async () => {
                    await saveEvent(currentEvent);
                    setMessage("Event saved to Firestore.");
                    setSuccessPopupMessage("Event saved.");
                  }}
                >
                  {eventSaveDisabled ? "Waiting for image URL..." : "Save event"}
                </button>
                    </>
                  );
                })()}
              </>
            ) : (
              <EmptyEditorState message="No event selected. Create a new event to begin." />
            )}
          </RecordEditorLayout>
          )
        ) : null}

        {activeSection === "videos" ? (
          cmsState.videos.length === 0 ? (
            <EmptyCollectionState
              title="Videos"
              message="No videos yet. Create one to populate the media feed."
              onCreate={() => {
                const next = createBlankMedia("video");
                setCmsState((current) => ({ ...current, videos: [next, ...current.videos] }));
                setSelection((current) => ({ ...current, videoId: next.id }));
              }}
            />
          ) : (
          <MediaSection
            title="Videos"
            items={cmsState.videos}
            selectedId={currentVideo?.id}
            onSelect={(id) => setSelection((current) => ({ ...current, videoId: id }))}
            onCreate={() => {
              const next = createBlankMedia("video");
              setCmsState((current) => ({ ...current, videos: [next, ...current.videos] }));
              setSelection((current) => ({ ...current, videoId: next.id }));
            }}
            onDelete={async () => {
              if (!currentVideo) return;
              await deleteVideo(currentVideo.id);
              const remaining = cmsState.videos.filter((item) => item.id !== currentVideo.id);
              setCmsState((current) => ({
                ...current,
                videos: remaining
              }));
              setSelection((current) => ({
                ...current,
                videoId: remaining[0]?.id ?? ""
              }));
              setMessage("Video deleted from Firestore and linked Firebase Storage assets.");
            }}
            currentItem={currentVideo}
            onChange={(patch) =>
              currentVideo && updateListRecord(setCmsState, "videos", currentVideo.id, patch)
            }
            onSave={async () => {
              if (!currentVideo) return;
              await saveVideo(currentVideo);
              setMessage("Video saved to Firestore.");
              setSuccessPopupMessage("Video saved.");
            }}
            onUpload={(file) =>
              currentVideo
                ? uploadAndSet(`videos/${currentVideo.id}`, file, `videos:${currentVideo.id}:thumbnail`, (url) =>
                    updateListRecord(setCmsState, "videos", currentVideo.id, {
                      thumbnailUrl: url
                    })
                  )
                : Promise.resolve()
            }
            uploadPending={videoSaveDisabled}
            emptyMessage="No videos yet. Create one to populate the media feed."
          />
          )
        ) : null}

        {activeSection === "lectures" ? (
          cmsState.lectures.length === 0 ? (
            <EmptyCollectionState
              title="Daily Lectures"
              message="No lectures yet. Create one to maintain the daily lecture feed."
              onCreate={() => {
                const next = createBlankMedia("lecture");
                setCmsState((current) => ({ ...current, lectures: [next, ...current.lectures] }));
                setSelection((current) => ({ ...current, lectureId: next.id }));
              }}
            />
          ) : (
          <MediaSection
            title="Daily Lectures"
            items={cmsState.lectures}
            selectedId={currentLecture?.id}
            onSelect={(id) => setSelection((current) => ({ ...current, lectureId: id }))}
            onCreate={() => {
              const next = createBlankMedia("lecture");
              setCmsState((current) => ({ ...current, lectures: [next, ...current.lectures] }));
              setSelection((current) => ({ ...current, lectureId: next.id }));
            }}
            onDelete={async () => {
              if (!currentLecture) return;
              await deleteLecture(currentLecture.id);
              const remaining = cmsState.lectures.filter((item) => item.id !== currentLecture.id);
              setCmsState((current) => ({
                ...current,
                lectures: remaining
              }));
              setSelection((current) => ({
                ...current,
                lectureId: remaining[0]?.id ?? ""
              }));
              setMessage("Lecture deleted from Firestore and linked Firebase Storage assets.");
            }}
            currentItem={currentLecture}
            onChange={(patch) =>
              currentLecture && updateListRecord(setCmsState, "lectures", currentLecture.id, patch)
            }
            onSave={async () => {
              if (!currentLecture) return;
              await saveLecture(currentLecture);
              setMessage("Lecture saved to Firestore.");
              setSuccessPopupMessage("Daily lecture saved.");
            }}
            onUpload={(file) =>
              currentLecture
                ? uploadAndSet(
                    `lectures/${currentLecture.id}`,
                    file,
                    `lectures:${currentLecture.id}:thumbnail`,
                    (url) =>
                      updateListRecord(setCmsState, "lectures", currentLecture.id, {
                        thumbnailUrl: url
                      })
                  )
                : Promise.resolve()
            }
            uploadPending={lectureSaveDisabled}
            emptyMessage="No lectures yet. Create one to maintain the daily lecture feed."
          />
          )
        ) : null}

        {activeSection === "blogs" ? (
          cmsState.blogs.length === 0 ? (
            <EmptyCollectionState
              title="Blogs"
              message="No blogs yet. Create one to publish social content."
              onCreate={() => {
                const next = createBlankBlog();
                setCmsState((current) => ({ ...current, blogs: [next, ...current.blogs] }));
                setSelection((current) => ({ ...current, blogId: next.id }));
              }}
            />
          ) : (
          <RecordEditorLayout
            title="Blogs"
            items={cmsState.blogs}
            selectedId={currentBlog?.id}
            getLabel={(item) => item.title}
            getMeta={(item) => `${item.authorName || "No author"} - ${item.commentCount} comments`}
            onSelect={(id) => setSelection((current) => ({ ...current, blogId: id }))}
            onCreate={() => {
              const next = createBlankBlog();
              setCmsState((current) => ({ ...current, blogs: [next, ...current.blogs] }));
              setSelection((current) => ({ ...current, blogId: next.id }));
            }}
            onDelete={async () => {
              if (!currentBlog) return;
              await deleteBlog(currentBlog.id);
              const remaining = cmsState.blogs.filter((item) => item.id !== currentBlog.id);
              setCmsState((current) => ({
                ...current,
                blogs: remaining
              }));
              setSelection((current) => ({
                ...current,
                blogId: remaining[0]?.id ?? ""
              }));
              setMessage("Blog deleted from Firestore and linked Firebase Storage assets.");
            }}
            emptyMessage="No blogs yet. Create one to publish social content."
          >
            {currentBlog ? (
              <>
                <InputField
                  label="Title"
                  value={currentBlog.title}
                  onChange={(value) =>
                    updateListRecord(setCmsState, "blogs", currentBlog.id, { title: value })
                  }
                />
                <div className="field-grid">
                  <InputField
                    label="Author"
                    value={currentBlog.authorName}
                    onChange={(value) =>
                      updateListRecord(setCmsState, "blogs", currentBlog.id, { authorName: value })
                    }
                  />
                  <Field label="Published date">
                    <input
                      className="field-input"
                      type="date"
                      value={currentBlog.publishedAt}
                      onChange={(event) =>
                        updateListRecord(setCmsState, "blogs", currentBlog.id, {
                          publishedAt: event.target.value
                        })
                      }
                    />
                  </Field>
                </div>
                <InputField
                  label="Cover image URL"
                  value={currentBlog.coverImageUrl}
                  onChange={(value) =>
                    updateListRecord(setCmsState, "blogs", currentBlog.id, {
                      coverImageUrl: value
                    })
                  }
                />
                <UploadButton
                  label="Upload cover image"
                  uploading={isUploadPending(`blogs:${currentBlog.id}:cover`)}
                  width="fit-content"
                  onChange={(event) =>
                    onFileSelected(event, (file) =>
                      uploadAndSet(
                        `blogs/${currentBlog.id}`,
                        file,
                        `blogs:${currentBlog.id}:cover`,
                        (url) =>
                          updateListRecord(setCmsState, "blogs", currentBlog.id, {
                            coverImageUrl: url
                          })
                      )
                    )
                  }
                />
                <UploadHelper
                  uploading={isUploadPending(`blogs:${currentBlog.id}:cover`)}
                  message="Uploading cover image and waiting for the Firebase URL..."
                />
                <TextAreaField
                  label="Excerpt"
                  value={currentBlog.excerpt}
                  onChange={(value) =>
                    updateListRecord(setCmsState, "blogs", currentBlog.id, {
                      excerpt: value
                    })
                  }
                  rows={3}
                />
                <TextAreaField
                  label="Body"
                  value={currentBlog.body}
                  onChange={(value) =>
                    updateListRecord(setCmsState, "blogs", currentBlog.id, { body: value })
                  }
                  rows={10}
                />
                <div className="field-grid">
                  <Field label="Likes">
                    <input
                      className="field-input"
                      type="number"
                      value={currentBlog.likeCount}
                      onChange={(event) =>
                        updateListRecord(setCmsState, "blogs", currentBlog.id, {
                          likeCount: Number.parseInt(event.target.value || "0", 10)
                        })
                      }
                    />
                  </Field>
                  <Field label="Comments">
                    <input
                      className="field-input"
                      type="number"
                      value={currentBlog.commentCount}
                      onChange={(event) =>
                        updateListRecord(setCmsState, "blogs", currentBlog.id, {
                          commentCount: Number.parseInt(event.target.value || "0", 10)
                        })
                      }
                    />
                  </Field>
                </div>
                <Field label="Published">
                  <ToggleButton
                    checked={currentBlog.published}
                    onChange={(next) =>
                      updateListRecord(setCmsState, "blogs", currentBlog.id, { published: next })
                    }
                  />
                </Field>
                <button
                  type="button"
                  className="primary-button"
                  disabled={blogSaveDisabled}
                  onClick={async () => {
                    await saveBlog(currentBlog);
                    setMessage("Blog saved to Firestore.");
                    setSuccessPopupMessage("Blog saved.");
                  }}
                >
                  {blogSaveDisabled ? "Waiting for image URL..." : "Save blog"}
                </button>
              </>
            ) : (
              <EmptyEditorState message="No blog selected. Create a new blog post to begin." />
            )}
          </RecordEditorLayout>
          )
        ) : null}

        {activeSection === "contact" ? (
          <ConfigSection
            title="Temple Contact"
            onSave={async () => {
              await saveTempleConfig(cmsState.templeConfig);
              setMessage("Temple contact saved to Firestore.");
            }}
          >
            <TextAreaField
              label="Address"
              value={cmsState.templeConfig.address}
              onChange={(value) =>
                setCmsState((current) => ({
                  ...current,
                  templeConfig: { ...current.templeConfig, address: value }
                }))
              }
              rows={4}
            />
            <div className="field-grid">
              <InputField
                label="Phone number"
                value={cmsState.templeConfig.phoneNumber}
                onChange={(value) =>
                  setCmsState((current) => ({
                    ...current,
                    templeConfig: { ...current.templeConfig, phoneNumber: value }
                  }))
                }
              />
              <InputField
                label="WhatsApp number"
                value={cmsState.templeConfig.whatsappNumber}
                onChange={(value) =>
                  setCmsState((current) => ({
                    ...current,
                    templeConfig: { ...current.templeConfig, whatsappNumber: value }
                  }))
                }
              />
            </div>
            <TextAreaField
              label="Timings"
              value={cmsState.templeConfig.timings}
              onChange={(value) =>
                setCmsState((current) => ({
                  ...current,
                  templeConfig: { ...current.templeConfig, timings: value }
                }))
              }
              rows={4}
            />
            <TextAreaField
              label="Support message"
              value={cmsState.templeConfig.supportMessage}
              onChange={(value) =>
                setCmsState((current) => ({
                  ...current,
                  templeConfig: { ...current.templeConfig, supportMessage: value }
                }))
              }
              rows={3}
            />
          </ConfigSection>
        ) : null}

        {activeSection === "donations" ? (
          <ConfigSection
            title="Donation Settings"
            onSave={async () => {
              await saveDonationConfig(cmsState.donationConfig);
              setMessage("Donation settings saved to Firestore.");
            }}
          >
            <InputField
              label="Primary UPI link"
              value={cmsState.donationConfig.primaryUpiLink}
              onChange={(value) =>
                setCmsState((current) => ({
                  ...current,
                  donationConfig: { ...current.donationConfig, primaryUpiLink: value }
                }))
              }
            />
            <InputField
              label="QR image URL"
              value={cmsState.donationConfig.qrImageUrl}
              onChange={(value) =>
                setCmsState((current) => ({
                  ...current,
                  donationConfig: { ...current.donationConfig, qrImageUrl: value }
                }))
              }
            />
            <label className="ghost-button" style={{ width: "fit-content" }}>
              Upload QR image
              <input
                hidden
                type="file"
                accept="image/*"
                onChange={(event) =>
                  onFileSelected(event, (file) =>
                    uploadAndSet("config/donations", file, "donations:config:qr", (url) =>
                      setCmsState((current) => ({
                        ...current,
                        donationConfig: { ...current.donationConfig, qrImageUrl: url }
                      }))
                    )
                  )
                }
              />
            </label>
            <div className="field-grid">
              <InputField
                label="80G WhatsApp number"
                value={cmsState.donationConfig.eightyGWhatsappNumber}
                onChange={(value) =>
                  setCmsState((current) => ({
                    ...current,
                    donationConfig: {
                      ...current.donationConfig,
                      eightyGWhatsappNumber: value
                    }
                  }))
                }
              />
              <InputField
                label="80G template"
                value={cmsState.donationConfig.eightyGTemplate}
                onChange={(value) =>
                  setCmsState((current) => ({
                    ...current,
                    donationConfig: { ...current.donationConfig, eightyGTemplate: value }
                  }))
                }
              />
            </div>
            <TextAreaField
              label="Helper description"
              value={cmsState.donationConfig.helperDescription}
              onChange={(value) =>
                setCmsState((current) => ({
                  ...current,
                  donationConfig: {
                    ...current.donationConfig,
                    helperDescription: value
                  }
                }))
              }
              rows={4}
            />
          </ConfigSection>
        ) : null}

        {activeSection === "moderation" ? (
          <section className="editor-panel editor-stack">
            {cmsState.comments.map((comment) => (
              <article key={comment.id} className="moderation-item">
                <div className="moderation-item__header">
                  <div>
                    <h4>{comment.userName}</h4>
                    <p>
                      {comment.blogTitle} - {comment.createdAt}
                    </p>
                  </div>
                  <span className={`status-chip status-chip--${comment.status}`}>{comment.status}</span>
                </div>
                <p className="moderation-item__text">{comment.text}</p>
                <div className="segmented-control" role="group" aria-label={`Status for ${comment.userName}`}>
                  {(["visible", "flagged", "hidden"] as const).map((status) => (
                    <button
                      key={status}
                      type="button"
                      className={comment.status === status ? "is-active" : ""}
                      onClick={async () => {
                        const nextComment = { ...comment, status };
                        setCmsState((current) => ({
                          ...current,
                          comments: current.comments.map((item) =>
                            item.id === comment.id ? nextComment : item
                          )
                        }));
                        await saveComment(nextComment);
                        setMessage("Comment moderation saved to Firestore.");
                      }}
                    >
                      {status}
                    </button>
                  ))}
                </div>
              </article>
            ))}
          </section>
        ) : null}
      </section>
      <SuccessPopup
        message={successPopupMessage}
        onClose={() => setSuccessPopupMessage(null)}
      />
    </main>
  );
}

function DashboardSummary({ cmsState }: { cmsState: CMSState }) {
  return (
    <div className="dashboard-grid">
      <section className="hero-panel">
        <div>
          <p className="eyebrow">Firebase-connected CMS</p>
          <h3>Firestore stores structure. Storage stores images.</h3>
          <p>
            This admin writes the same content model the Android app is designed to
            read: darshans, events, videos, lectures, blogs, comments, and app config.
          </p>
        </div>
      </section>
      <section className="summary-card">
        <p className="eyebrow">Collections</p>
        <h3>{cmsState.darshans.length + cmsState.events.length + cmsState.blogs.length}</h3>
        <p>Darshans, events, and blogs currently loaded from Firestore.</p>
      </section>
      <section className="summary-card">
        <p className="eyebrow">Media</p>
        <h3>{cmsState.videos.length + cmsState.lectures.length}</h3>
        <p>Videos and lectures available for Home and Media.</p>
      </section>
      <section className="summary-card">
        <p className="eyebrow">Moderation</p>
        <h3>{cmsState.comments.filter((item) => item.status === "flagged").length}</h3>
        <p>Flagged comments needing staff attention.</p>
      </section>
    </div>
  );
}

function CollectionList<T extends { id: string }>({
  title,
  items,
  selectedId,
  getLabel,
  getMeta,
  onSelect,
  onCreate,
  onDelete,
  emptyMessage
}: {
  title: string;
  items: T[];
  selectedId?: string;
  getLabel: (item: T) => string;
  getMeta: (item: T) => string;
  onSelect: (id: string) => void;
  onCreate: () => void;
  onDelete: () => void;
  emptyMessage?: string;
}) {
  return (
    <section className="collection-panel">
      <div className="panel-header">
        <div>
          <p className="eyebrow">Collection</p>
          <h3>{title}</h3>
        </div>
        <button type="button" className="primary-button" onClick={onCreate}>
          Create new
        </button>
      </div>
      <div className="record-list">
        {items.length > 0 ? (
          items.map((item) => (
            <button
              key={item.id}
              type="button"
              className={`record-item ${selectedId === item.id ? "is-selected" : ""}`}
              onClick={() => onSelect(item.id)}
            >
              <span className="record-item__title">{getLabel(item)}</span>
              <small className="record-item__meta">{getMeta(item)}</small>
            </button>
          ))
        ) : (
          <EmptyEditorState message={emptyMessage ?? `No ${title.toLowerCase()} yet. Create one to begin.`} />
        )}
      </div>
      <button
        type="button"
        className="danger-button"
        disabled={items.length === 0 || !selectedId}
        onClick={onDelete}
      >
        Delete selected
      </button>
    </section>
  );
}

function RecordEditorLayout<T extends { id: string }>({
  children,
  ...props
}: ComponentProps<typeof CollectionList<T>> & { children: ReactNode }) {
  return (
    <section className="editor-layout">
      <CollectionList {...props} />
      <section className="editor-panel editor-stack">{children}</section>
    </section>
  );
}

function EmptyCollectionState({
  title,
  message,
  onCreate
}: {
  title: string;
  message: string;
  onCreate: () => void;
}) {
  return (
    <section className="editor-panel editor-stack" style={{ maxWidth: 720 }}>
      <div className="panel-header">
        <div>
          <p className="eyebrow">Collection empty</p>
          <h3>{title}</h3>
        </div>
        <button type="button" className="primary-button" onClick={onCreate}>
          Create new
        </button>
      </div>
      <EmptyEditorState message={message} />
    </section>
  );
}

function MediaSection({
  title,
  items,
  selectedId,
  onSelect,
  onCreate,
  onDelete,
  currentItem,
  onChange,
  onSave,
  onUpload,
  uploadPending,
  emptyMessage
}: {
  title: string;
  items: MediaRecord[];
  selectedId?: string;
  onSelect: (id: string) => void;
  onCreate: () => void;
  onDelete: () => void;
  currentItem?: MediaRecord;
  onChange: (patch: Partial<MediaRecord>) => void;
  onSave: () => Promise<void>;
  onUpload: (file: File) => Promise<void>;
  uploadPending: boolean;
  emptyMessage?: string;
}) {
  return (
    <RecordEditorLayout
      title={title}
      items={items}
      selectedId={selectedId}
      getLabel={(item) => item.title}
      getMeta={(item) => `${item.publishedAt} - ${item.published ? "Published" : "Draft"}`}
      onSelect={onSelect}
      onCreate={onCreate}
      onDelete={onDelete}
      emptyMessage={emptyMessage}
    >
      {currentItem ? (
        <>
          <InputField label="Title" value={currentItem.title} onChange={(value) => onChange({ title: value })} />
          <InputField
            label="YouTube URL"
            value={currentItem.youtubeUrl}
            onChange={(value) => onChange({ youtubeUrl: value })}
          />
          <div className="field-grid">
            <InputField
              label="Thumbnail URL"
              value={currentItem.thumbnailUrl}
              onChange={(value) => onChange({ thumbnailUrl: value })}
            />
            <Field label="Published date">
              <input
                className="field-input"
                type="date"
                value={currentItem.publishedAt}
                onChange={(event) => onChange({ publishedAt: event.target.value })}
              />
            </Field>
          </div>
          <UploadButton
            label="Upload thumbnail"
            uploading={uploadPending}
            width="fit-content"
            onChange={(event) =>
              onFileSelected(event, (file) => {
                void onUpload(file);
              })
            }
          />
          <UploadHelper
            uploading={uploadPending}
            message="Uploading thumbnail and waiting for the Firebase URL..."
          />
          <Field label="Published">
            <ToggleButton checked={currentItem.published} onChange={(next) => onChange({ published: next })} />
          </Field>
          <button type="button" className="primary-button" disabled={uploadPending} onClick={onSave}>
            {uploadPending ? "Waiting for image URL..." : `Save ${title.toLowerCase()}`}
          </button>
        </>
      ) : (
        <EmptyEditorState message={emptyMessage ?? `No ${title.toLowerCase()} selected. Create one to begin.`} />
      )}
    </RecordEditorLayout>
  );
}

function UploadButton({
  label,
  uploading,
  onChange,
  width
}: {
  label: string;
  uploading: boolean;
  onChange: (event: ChangeEvent<HTMLInputElement>) => void;
  width?: string;
}) {
  return (
    <label
      className={`ghost-button upload-button ${uploading ? "is-disabled" : ""}`}
      style={width ? { width } : undefined}
    >
      {uploading ? "Uploading..." : label}
      <input
        hidden
        disabled={uploading}
        type="file"
        accept="image/*"
        onChange={onChange}
      />
    </label>
  );
}

function UploadHelper({
  uploading,
  message
}: {
  uploading: boolean;
  message: string;
}) {
  if (!uploading) {
    return null;
  }

  return <p className="upload-helper">{message}</p>;
}

function SuccessPopup({
  message,
  onClose
}: {
  message: string | null;
  onClose: () => void;
}) {
  if (!message) {
    return null;
  }

  return (
    <div className="success-popup" role="status" aria-live="polite">
      <div className="success-popup__card">
        <strong>Saved</strong>
        <p>{message}</p>
        <button type="button" className="ghost-button" onClick={onClose}>
          Close
        </button>
      </div>
    </div>
  );
}

function ConfigSection({
  title,
  children,
  onSave
}: {
  title: string;
  children: ReactNode;
  onSave: () => Promise<void>;
}) {
  return (
    <section className="editor-panel editor-stack">
      <div className="panel-header panel-header--stacked">
        <div>
          <p className="eyebrow">Configuration</p>
          <h3>{title}</h3>
        </div>
      </div>
      {children}
      <button type="button" className="primary-button" onClick={onSave}>
        Save {title.toLowerCase()}
      </button>
    </section>
  );
}

function InputField({
  label,
  value,
  onChange
}: {
  label: string;
  value: string;
  onChange: (value: string) => void;
}) {
  return (
    <Field label={label}>
      <input className="field-input" value={value} onChange={(event) => onChange(event.target.value)} />
    </Field>
  );
}

function TextAreaField({
  label,
  value,
  onChange,
  rows
}: {
  label: string;
  value: string;
  onChange: (value: string) => void;
  rows: number;
}) {
  return (
    <Field label={label}>
      <textarea
        className="field-textarea"
        rows={rows}
        value={value}
        onChange={(event) => onChange(event.target.value)}
      />
    </Field>
  );
}

function Field({
  label,
  children
}: {
  label: string;
  children: ReactNode;
}) {
  return (
    <label className="field">
      <span className="field-label">{label}</span>
      {children}
    </label>
  );
}

function ToggleButton({
  checked,
  onChange
}: {
  checked: boolean;
  onChange: (next: boolean) => void;
}) {
  return (
    <div className="segmented-control" role="group" aria-label="toggle">
      <button type="button" className={checked ? "is-active" : ""} onClick={() => onChange(true)}>
        Enabled
      </button>
      <button type="button" className={!checked ? "is-active" : ""} onClick={() => onChange(false)}>
        Disabled
      </button>
    </div>
  );
}

function CenteredState({ title, body }: { title: string; body: string }) {
  return (
    <main className="admin-shell">
      <section className="workspace" style={{ gridColumn: "1 / -1" }}>
        <section className="empty-editor">
          <p className="eyebrow">Status</p>
          <h3>{title}</h3>
          <p>{body}</p>
        </section>
      </section>
    </main>
  );
}

function EmptyEditorState({ message }: { message: string }) {
  return (
    <section className="empty-editor">
      <p className="eyebrow">Nothing selected</p>
      <h3>Start with a new item</h3>
      <p>{message}</p>
    </section>
  );
}

function updateDarshan(
  setCmsState: Dispatch<SetStateAction<CMSState>>,
  id: string,
  patch: Partial<DarshanRecord>
) {
  setCmsState((current) => ({
    ...current,
    darshans: current.darshans.map((item) => (item.id === id ? { ...item, ...patch } : item))
  }));
}

function updateDarshanImage(
  setCmsState: Dispatch<SetStateAction<CMSState>>,
  darshanId: string,
  imageId: string,
  patch: Partial<DarshanImage>
) {
  setCmsState((current) => ({
    ...current,
    darshans: current.darshans.map((darshan) =>
      darshan.id === darshanId
        ? {
            ...darshan,
            images: darshan.images.map((image) =>
              image.id === imageId ? { ...image, ...patch } : image
            )
          }
        : darshan
    )
  }));
}

function setFeaturedDarshanImage(
  setCmsState: Dispatch<SetStateAction<CMSState>>,
  darshanId: string,
  imageId: string
) {
  setCmsState((current) => ({
    ...current,
    darshans: current.darshans.map((darshan) =>
      darshan.id === darshanId
        ? {
            ...darshan,
            featuredImageId: imageId,
            images: darshan.images.map((image) => ({
              ...image,
              isFeatured: image.id === imageId
            }))
          }
        : darshan
    )
  }));
}

function addDarshanImage(
  setCmsState: Dispatch<SetStateAction<CMSState>>,
  darshanId: string
) {
  setCmsState((current) => ({
    ...current,
    darshans: current.darshans.map((darshan) =>
      darshan.id === darshanId
        ? {
            ...darshan,
            images: [
              ...darshan.images,
              {
                id: `darshan-image-${Date.now()}`,
                imageUrl: "",
                caption: "",
                isFeatured: false,
                sortOrder: darshan.images.length + 1
              }
            ]
          }
        : darshan
    )
  }));
}

function updateListRecord<K extends "events" | "videos" | "lectures" | "blogs">(
  setCmsState: Dispatch<SetStateAction<CMSState>>,
  key: K,
  id: string,
  patch: Partial<CMSState[K][number]>
) {
  setCmsState((current) => ({
    ...current,
    [key]: current[key].map((item) => (item.id === id ? { ...item, ...patch } : item))
  }));
}

function onFileSelected(
  event: ChangeEvent<HTMLInputElement>,
  callback: (file: File) => void
) {
  const file = event.target.files?.[0];
  if (file) {
    callback(file);
  }
  event.target.value = "";
}

function getErrorMessage(error: unknown) {
  if (error instanceof Error) {
    return error.message;
  }

  return "Something went wrong while communicating with Firebase.";
}
