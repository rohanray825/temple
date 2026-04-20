"use client";

import type { ReactNode } from "react";
import { useEffect, useMemo, useState } from "react";
import {
  CMSSection,
  CMSState,
  BlogRecord,
  CommentRecord,
  DarshanImage,
  DarshanRecord,
  DonationConfig,
  EventRecord,
  MediaRecord,
  TempleConfig,
  createBlankBlog,
  createBlankDarshan,
  createBlankEvent,
  createBlankMedia,
  createId,
  initialCMSState,
  localStorageKey,
  sectionMeta
} from "../lib/cms";

type Selection = {
  section: Exclude<CMSSection, "dashboard" | "contact" | "donations" | "moderation">;
  id: string;
};

export function AdminConsole() {
  const [cmsState, setCmsState] = useState<CMSState>(initialCMSState);
  const [activeSection, setActiveSection] = useState<CMSSection>("dashboard");
  const [selection, setSelection] = useState<Selection>({
    section: "darshans",
    id: initialCMSState.darshans[0]?.id ?? ""
  });
  const [hydrated, setHydrated] = useState(false);
  const [savePulse, setSavePulse] = useState("All changes stored locally");

  useEffect(() => {
    const saved = window.localStorage.getItem(localStorageKey);
    if (saved) {
      try {
        const parsed = JSON.parse(saved) as CMSState;
        setCmsState(parsed);
      } catch {
        window.localStorage.removeItem(localStorageKey);
      }
    }
    setHydrated(true);
  }, []);

  useEffect(() => {
    if (!hydrated) {
      return;
    }
    window.localStorage.setItem(localStorageKey, JSON.stringify(cmsState));
    setSavePulse(`Saved locally at ${new Date().toLocaleTimeString()}`);
  }, [cmsState, hydrated]);

  useEffect(() => {
    if (activeSection === "darshans" && !selection.id && cmsState.darshans[0]) {
      setSelection({ section: "darshans", id: cmsState.darshans[0].id });
    }
    if (activeSection === "events" && selection.section !== "events" && cmsState.events[0]) {
      setSelection({ section: "events", id: cmsState.events[0].id });
    }
    if (activeSection === "videos" && selection.section !== "videos" && cmsState.videos[0]) {
      setSelection({ section: "videos", id: cmsState.videos[0].id });
    }
    if (activeSection === "lectures" && selection.section !== "lectures" && cmsState.lectures[0]) {
      setSelection({ section: "lectures", id: cmsState.lectures[0].id });
    }
    if (activeSection === "blogs" && selection.section !== "blogs" && cmsState.blogs[0]) {
      setSelection({ section: "blogs", id: cmsState.blogs[0].id });
    }
  }, [activeSection, cmsState, selection.id, selection.section]);

  const homeSliderSummary = useMemo(() => {
    const publishedDarshan = cmsState.darshans.filter((item) => item.published).slice(0, 1).length;
    const publishedEvents = cmsState.events.filter((item) => item.published).slice(0, 3).length;
    const publishedLectures = cmsState.lectures.filter((item) => item.published).slice(0, 1).length;
    const publishedVideos = cmsState.videos.filter((item) => item.published).slice(0, 1).length;

    return {
      darshan: publishedDarshan,
      events: publishedEvents,
      media: publishedLectures > 0 ? 1 : publishedVideos
    };
  }, [cmsState]);

  const counts = {
    darshans: cmsState.darshans.length,
    events: cmsState.events.length,
    videos: cmsState.videos.length,
    lectures: cmsState.lectures.length,
    blogs: cmsState.blogs.length,
    flaggedComments: cmsState.comments.filter((comment) => comment.status === "flagged").length
  };

  return (
    <main className="admin-shell">
      <aside className="sidebar">
        <div className="brand-panel">
          <span className="brand-badge">CMS</span>
          <h1>Sri Gokul Dham</h1>
          <p>
            Content operations workspace for Home slider, Social, Media, temple
            info, and donation support.
          </p>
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
          <p className="sidebar-card__eyebrow">Home slider health</p>
          <ul className="metric-list">
            <li>
              <span>Featured darshan</span>
              <strong>{homeSliderSummary.darshan}/1</strong>
            </li>
            <li>
              <span>Upcoming events</span>
              <strong>{homeSliderSummary.events}/3</strong>
            </li>
            <li>
              <span>Lecture or video</span>
              <strong>{homeSliderSummary.media}/1</strong>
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
            <span className="status-pill">{hydrated ? savePulse : "Loading local workspace..."}</span>
            <button
              type="button"
              className="ghost-button"
              onClick={() => {
                window.localStorage.removeItem(localStorageKey);
                setCmsState(initialCMSState);
                setActiveSection("dashboard");
                setSelection({
                  section: "darshans",
                  id: initialCMSState.darshans[0]?.id ?? ""
                });
              }}
            >
              Reset sample data
            </button>
          </div>
        </header>

        {activeSection === "dashboard" ? (
          <DashboardView counts={counts} cmsState={cmsState} />
        ) : null}

        {activeSection === "darshans" ? (
          <CollectionWorkspace
            title="Daily Darshans"
            summary="Exactly one featured image per darshan should power Home and wallpaper flows."
            items={cmsState.darshans}
            selectedId={selection.section === "darshans" ? selection.id : ""}
            getLabel={(item) => item.title}
            getMeta={(item) => `${item.date} - ${item.images.length} images`}
            onSelect={(id) => setSelection({ section: "darshans", id })}
            onCreate={() => {
              const next = createBlankDarshan();
              setCmsState((current) => ({ ...current, darshans: [next, ...current.darshans] }));
              setSelection({ section: "darshans", id: next.id });
            }}
            onDelete={(id) =>
              setCmsState((current) => ({
                ...current,
                darshans: current.darshans.filter((item) => item.id !== id)
              }))
            }
          >
            <DarshanEditor
              record={cmsState.darshans.find((item) => item.id === selection.id) ?? cmsState.darshans[0]}
              onChange={(record) =>
                setCmsState((current) => ({
                  ...current,
                  darshans: current.darshans.map((item) => (item.id === record.id ? record : item))
                }))
              }
            />
          </CollectionWorkspace>
        ) : null}

        {activeSection === "events" ? (
          <CollectionWorkspace
            title="Events"
            summary="Manage Social event entries and the optional donation flow with deferred 80G helper exposure."
            items={cmsState.events}
            selectedId={selection.section === "events" ? selection.id : ""}
            getLabel={(item) => item.title}
            getMeta={(item) =>
              `${formatDateTime(item.eventDateTime)} - ${item.donationEnabled ? "Donation enabled" : "No donation"}`
            }
            onSelect={(id) => setSelection({ section: "events", id })}
            onCreate={() => {
              const next = createBlankEvent();
              setCmsState((current) => ({ ...current, events: [next, ...current.events] }));
              setSelection({ section: "events", id: next.id });
            }}
            onDelete={(id) =>
              setCmsState((current) => ({
                ...current,
                events: current.events.filter((item) => item.id !== id)
              }))
            }
          >
            <EventEditor
              record={cmsState.events.find((item) => item.id === selection.id) ?? cmsState.events[0]}
              donationConfig={cmsState.donationConfig}
              onChange={(record) =>
                setCmsState((current) => ({
                  ...current,
                  events: current.events.map((item) => (item.id === record.id ? record : item))
                }))
              }
            />
          </CollectionWorkspace>
        ) : null}

        {activeSection === "videos" ? (
          <CollectionWorkspace
            title="Videos"
            summary="Curate externally hosted YouTube entries surfaced in Media and Home."
            items={cmsState.videos}
            selectedId={selection.section === "videos" ? selection.id : ""}
            getLabel={(item) => item.title}
            getMeta={(item) => `${item.publishedAt} - ${item.published ? "Published" : "Draft"}`}
            onSelect={(id) => setSelection({ section: "videos", id })}
            onCreate={() => {
              const next = createBlankMedia("video");
              setCmsState((current) => ({ ...current, videos: [next, ...current.videos] }));
              setSelection({ section: "videos", id: next.id });
            }}
            onDelete={(id) =>
              setCmsState((current) => ({
                ...current,
                videos: current.videos.filter((item) => item.id !== id)
              }))
            }
          >
            <MediaEditor
              label="Video"
              record={cmsState.videos.find((item) => item.id === selection.id) ?? cmsState.videos[0]}
              onChange={(record) =>
                setCmsState((current) => ({
                  ...current,
                  videos: current.videos.map((item) => (item.id === record.id ? record : item))
                }))
              }
            />
          </CollectionWorkspace>
        ) : null}

        {activeSection === "lectures" ? (
          <CollectionWorkspace
            title="Daily Lectures"
            summary="Maintain the lecture feed that fills the Home slider when available."
            items={cmsState.lectures}
            selectedId={selection.section === "lectures" ? selection.id : ""}
            getLabel={(item) => item.title}
            getMeta={(item) => `${item.publishedAt} - ${item.published ? "Published" : "Draft"}`}
            onSelect={(id) => setSelection({ section: "lectures", id })}
            onCreate={() => {
              const next = createBlankMedia("lecture");
              setCmsState((current) => ({ ...current, lectures: [next, ...current.lectures] }));
              setSelection({ section: "lectures", id: next.id });
            }}
            onDelete={(id) =>
              setCmsState((current) => ({
                ...current,
                lectures: current.lectures.filter((item) => item.id !== id)
              }))
            }
          >
            <MediaEditor
              label="Lecture"
              record={cmsState.lectures.find((item) => item.id === selection.id) ?? cmsState.lectures[0]}
              onChange={(record) =>
                setCmsState((current) => ({
                  ...current,
                  lectures: current.lectures.map((item) => (item.id === record.id ? record : item))
                }))
              }
            />
          </CollectionWorkspace>
        ) : null}

        {activeSection === "blogs" ? (
          <CollectionWorkspace
            title="Blogs"
            summary="Write Social posts that can expand in place and show likes and comments."
            items={cmsState.blogs}
            selectedId={selection.section === "blogs" ? selection.id : ""}
            getLabel={(item) => item.title}
            getMeta={(item) => `${item.authorName || "No author"} - ${item.commentCount} comments`}
            onSelect={(id) => setSelection({ section: "blogs", id })}
            onCreate={() => {
              const next = createBlankBlog();
              setCmsState((current) => ({ ...current, blogs: [next, ...current.blogs] }));
              setSelection({ section: "blogs", id: next.id });
            }}
            onDelete={(id) =>
              setCmsState((current) => ({
                ...current,
                blogs: current.blogs.filter((item) => item.id !== id)
              }))
            }
          >
            <BlogEditor
              record={cmsState.blogs.find((item) => item.id === selection.id) ?? cmsState.blogs[0]}
              onChange={(record) =>
                setCmsState((current) => ({
                  ...current,
                  blogs: current.blogs.map((item) => (item.id === record.id ? record : item))
                }))
              }
            />
          </CollectionWorkspace>
        ) : null}

        {activeSection === "contact" ? (
          <TempleConfigEditor
            config={cmsState.templeConfig}
            onChange={(config) => setCmsState((current) => ({ ...current, templeConfig: config }))}
          />
        ) : null}

        {activeSection === "donations" ? (
          <DonationConfigEditor
            config={cmsState.donationConfig}
            events={cmsState.events}
            onChange={(config) => setCmsState((current) => ({ ...current, donationConfig: config }))}
          />
        ) : null}

        {activeSection === "moderation" ? (
          <ModerationEditor
            comments={cmsState.comments}
            onChange={(comments) => setCmsState((current) => ({ ...current, comments }))}
          />
        ) : null}
      </section>
    </main>
  );
}

function DashboardView({
  counts,
  cmsState
}: {
  counts: {
    darshans: number;
    events: number;
    videos: number;
    lectures: number;
    blogs: number;
    flaggedComments: number;
  };
  cmsState: CMSState;
}) {
  return (
    <div className="dashboard-grid">
      <section className="hero-panel">
        <div>
          <p className="eyebrow">Publishing posture</p>
          <h3>Premium dark mobile app with Social-driven content flow</h3>
          <p>
            The Android app expects one featured darshan, upcoming events, and the
            latest lecture or video to power Home. Use this workspace to keep that
            mix healthy before Firebase CRUD is wired end to end.
          </p>
        </div>
        <div className="hero-stats">
          <StatCard label="Darshans" value={counts.darshans} accent="violet" />
          <StatCard label="Events" value={counts.events} accent="cyan" />
          <StatCard label="Blogs" value={counts.blogs} accent="gold" />
          <StatCard label="Flagged comments" value={counts.flaggedComments} accent="violet" />
        </div>
      </section>

      <section className="summary-card">
        <p className="eyebrow">Home slider rule</p>
        <h3>Current candidates</h3>
        <ul className="metric-list">
          <li>
            <span>Featured darshan</span>
            <strong>{cmsState.darshans.filter((item) => item.published).slice(0, 1).length}</strong>
          </li>
          <li>
            <span>Upcoming events</span>
            <strong>{cmsState.events.filter((item) => item.published).slice(0, 3).length}</strong>
          </li>
          <li>
            <span>Lectures</span>
            <strong>{cmsState.lectures.filter((item) => item.published).length}</strong>
          </li>
          <li>
            <span>Videos</span>
            <strong>{cmsState.videos.filter((item) => item.published).length}</strong>
          </li>
        </ul>
      </section>

      <section className="summary-card">
        <p className="eyebrow">Operational notes</p>
        <h3>Current implementation rules</h3>
        <ul className="check-list">
          <li>Gender is button-based in profile setup.</li>
          <li>Events and blogs surface together under Social.</li>
          <li>80G help stays optional and appears after event donate tap.</li>
          <li>Wallpaper automation remains opt-in.</li>
        </ul>
      </section>

      <section className="summary-card">
        <p className="eyebrow">Temple contact snapshot</p>
        <h3>{cmsState.templeConfig.phoneNumber}</h3>
        <p>{cmsState.templeConfig.address}</p>
        <p>{cmsState.templeConfig.timings}</p>
      </section>
    </div>
  );
}

function CollectionWorkspace<T extends { id: string }>({
  title,
  summary,
  items,
  selectedId,
  getLabel,
  getMeta,
  onSelect,
  onCreate,
  onDelete,
  children
}: {
  title: string;
  summary: string;
  items: T[];
  selectedId: string;
  getLabel: (item: T) => string;
  getMeta: (item: T) => string;
  onSelect: (id: string) => void;
  onCreate: () => void;
  onDelete: (id: string) => void;
  children: ReactNode;
}) {
  return (
    <div className="editor-layout">
      <section className="collection-panel">
        <div className="panel-header">
          <div>
            <p className="eyebrow">Collection</p>
            <h3>{title}</h3>
            <p>{summary}</p>
          </div>
          <button type="button" className="primary-button" onClick={onCreate}>
            Create new
          </button>
        </div>

        <div className="record-list" role="list">
          {items.map((item) => (
            <button
              key={item.id}
              type="button"
              className={`record-item ${selectedId === item.id ? "is-selected" : ""}`}
              onClick={() => onSelect(item.id)}
            >
              <span className="record-item__title">{getLabel(item)}</span>
              <small className="record-item__meta">{getMeta(item)}</small>
            </button>
          ))}
        </div>

        {selectedId ? (
          <button type="button" className="danger-button" onClick={() => onDelete(selectedId)}>
            Delete selected
          </button>
        ) : null}
      </section>

      <section className="editor-panel">{children}</section>
    </div>
  );
}

function DarshanEditor({
  record,
  onChange
}: {
  record?: DarshanRecord;
  onChange: (record: DarshanRecord) => void;
}) {
  if (!record) {
    return <EmptyEditorState message="Create a darshan to begin managing daily images." />;
  }

  return (
    <div className="editor-stack">
      <EditorHeader
        title={record.title}
        subtitle="Maintain multiple daily images and enforce one featured image for Home and wallpaper flows."
      />

      <Field label="Title">
        <input
          className="field-input"
          value={record.title}
          onChange={(event) => onChange({ ...record, title: event.target.value })}
        />
      </Field>

      <div className="field-grid">
        <Field label="Date">
          <input
            className="field-input"
            type="date"
            value={record.date}
            onChange={(event) => onChange({ ...record, date: event.target.value })}
          />
        </Field>

        <Field label="Publish state">
          <TogglePill
            checked={record.published}
            onChange={(next) => onChange({ ...record, published: next })}
            trueLabel="Published"
            falseLabel="Draft"
          />
        </Field>
      </div>

      <Field label="Description">
        <textarea
          className="field-textarea"
          rows={4}
          value={record.description}
          onChange={(event) => onChange({ ...record, description: event.target.value })}
        />
      </Field>

      <div className="panel-subheader">
        <div>
          <p className="eyebrow">Images</p>
          <h4>Featured image required</h4>
        </div>
        <button
          type="button"
          className="ghost-button"
          onClick={() =>
            onChange({
              ...record,
              images: [
                ...record.images,
                {
                  id: createId("darshan-image"),
                  imageUrl: "",
                  caption: "",
                  isFeatured: false,
                  sortOrder: record.images.length + 1
                }
              ]
            })
          }
        >
          Add image
        </button>
      </div>

      <div className="nested-stack">
        {record.images.map((image, index) => (
          <ImageEditorRow
            key={image.id}
            image={image}
            index={index}
            canDelete={record.images.length > 1}
            onChange={(nextImage) =>
              onChange({
                ...record,
                featuredImageId: nextImage.isFeatured ? nextImage.id : record.featuredImageId,
                images: reconcileFeaturedImage(
                  record.images.map((item) => (item.id === image.id ? nextImage : item)),
                  nextImage.isFeatured ? nextImage.id : record.featuredImageId
                )
              })
            }
            onDelete={() => {
              const remaining = record.images.filter((item) => item.id !== image.id);
              const fallbackFeaturedId =
                record.featuredImageId === image.id ? remaining[0]?.id ?? "" : record.featuredImageId;
              onChange({
                ...record,
                featuredImageId: fallbackFeaturedId,
                images: reconcileFeaturedImage(remaining, fallbackFeaturedId)
              });
            }}
            onFeature={() =>
              onChange({
                ...record,
                featuredImageId: image.id,
                images: reconcileFeaturedImage(record.images, image.id)
              })
            }
          />
        ))}
      </div>
    </div>
  );
}

function EventEditor({
  record,
  donationConfig,
  onChange
}: {
  record?: EventRecord;
  donationConfig: DonationConfig;
  onChange: (record: EventRecord) => void;
}) {
  if (!record) {
    return <EmptyEditorState message="Create an event to configure Social content and donation behavior." />;
  }

  return (
    <div className="editor-stack">
      <EditorHeader
        title={record.title}
        subtitle="Events live under Social and can expand in place. Donation can be enabled per event."
      />

      <Field label="Title">
        <input
          className="field-input"
          value={record.title}
          onChange={(event) => onChange({ ...record, title: event.target.value })}
        />
      </Field>

      <div className="field-grid">
        <Field label="Event date and time">
          <input
            className="field-input"
            type="datetime-local"
            value={record.eventDateTime}
            onChange={(event) => onChange({ ...record, eventDateTime: event.target.value })}
          />
        </Field>

        <Field label="Venue">
          <input
            className="field-input"
            value={record.venue}
            onChange={(event) => onChange({ ...record, venue: event.target.value })}
          />
        </Field>
      </div>

      <Field label="Cover image URL">
        <input
          className="field-input"
          value={record.coverImageUrl}
          onChange={(event) => onChange({ ...record, coverImageUrl: event.target.value })}
        />
      </Field>

      <Field label="Description">
        <textarea
          className="field-textarea"
          rows={5}
          value={record.description}
          onChange={(event) => onChange({ ...record, description: event.target.value })}
        />
      </Field>

      <div className="field-grid">
        <Field label="Publish state">
          <TogglePill
            checked={record.published}
            onChange={(next) => onChange({ ...record, published: next })}
            trueLabel="Published"
            falseLabel="Draft"
          />
        </Field>

        <Field label="Donation enabled">
          <TogglePill
            checked={record.donationEnabled}
            onChange={(next) =>
              onChange({
                ...record,
                donationEnabled: next,
                upiLink: next ? record.upiLink || donationConfig.primaryUpiLink : ""
              })
            }
            trueLabel="Enabled"
            falseLabel="Disabled"
          />
        </Field>
      </div>

      {record.donationEnabled ? (
        <section className="callout-card">
          <p className="eyebrow">Donation behavior</p>
          <p>
            The 80G helper is optional and should only appear after the user taps
            the event donation action in the app.
          </p>
          <Field label="Event UPI deep link">
            <input
              className="field-input"
              value={record.upiLink}
              onChange={(event) => onChange({ ...record, upiLink: event.target.value })}
            />
          </Field>
        </section>
      ) : null}
    </div>
  );
}

function MediaEditor({
  label,
  record,
  onChange
}: {
  label: string;
  record?: MediaRecord;
  onChange: (record: MediaRecord) => void;
}) {
  if (!record) {
    return <EmptyEditorState message={`Create a ${label.toLowerCase()} entry to continue.`} />;
  }

  return (
    <div className="editor-stack">
      <EditorHeader
        title={record.title}
        subtitle={`${label} entries are curated YouTube links surfaced in Media and occasionally on Home.`}
      />

      <Field label={`${label} title`}>
        <input
          className="field-input"
          value={record.title}
          onChange={(event) => onChange({ ...record, title: event.target.value })}
        />
      </Field>

      <Field label="YouTube URL">
        <input
          className="field-input"
          value={record.youtubeUrl}
          onChange={(event) => onChange({ ...record, youtubeUrl: event.target.value })}
        />
      </Field>

      <div className="field-grid">
        <Field label="Thumbnail URL">
          <input
            className="field-input"
            value={record.thumbnailUrl}
            onChange={(event) => onChange({ ...record, thumbnailUrl: event.target.value })}
          />
        </Field>

        <Field label="Published date">
          <input
            className="field-input"
            type="date"
            value={record.publishedAt}
            onChange={(event) => onChange({ ...record, publishedAt: event.target.value })}
          />
        </Field>
      </div>

      <Field label="Publish state">
        <TogglePill
          checked={record.published}
          onChange={(next) => onChange({ ...record, published: next })}
          trueLabel="Published"
          falseLabel="Draft"
        />
      </Field>
    </div>
  );
}

function BlogEditor({
  record,
  onChange
}: {
  record?: BlogRecord;
  onChange: (record: BlogRecord) => void;
}) {
  if (!record) {
    return <EmptyEditorState message="Create a blog post to start populating Social content." />;
  }

  return (
    <div className="editor-stack">
      <EditorHeader
        title={record.title}
        subtitle="Blog cards expand in place inside Social and reveal likes and comments."
      />

      <Field label="Title">
        <input
          className="field-input"
          value={record.title}
          onChange={(event) => onChange({ ...record, title: event.target.value })}
        />
      </Field>

      <div className="field-grid">
        <Field label="Author">
          <input
            className="field-input"
            value={record.authorName}
            onChange={(event) => onChange({ ...record, authorName: event.target.value })}
          />
        </Field>

        <Field label="Published date">
          <input
            className="field-input"
            type="date"
            value={record.publishedAt}
            onChange={(event) => onChange({ ...record, publishedAt: event.target.value })}
          />
        </Field>
      </div>

      <Field label="Cover image URL">
        <input
          className="field-input"
          value={record.coverImageUrl}
          onChange={(event) => onChange({ ...record, coverImageUrl: event.target.value })}
        />
      </Field>

      <Field label="Excerpt">
        <textarea
          className="field-textarea"
          rows={3}
          value={record.excerpt}
          onChange={(event) => onChange({ ...record, excerpt: event.target.value })}
        />
      </Field>

      <Field label="Body">
        <textarea
          className="field-textarea field-textarea--long"
          rows={10}
          value={record.body}
          onChange={(event) => onChange({ ...record, body: event.target.value })}
        />
      </Field>

      <div className="field-grid">
        <Field label="Likes">
          <input
            className="field-input"
            type="number"
            value={record.likeCount}
            onChange={(event) =>
              onChange({ ...record, likeCount: Number.parseInt(event.target.value || "0", 10) })
            }
          />
        </Field>

        <Field label="Comments">
          <input
            className="field-input"
            type="number"
            value={record.commentCount}
            onChange={(event) =>
              onChange({ ...record, commentCount: Number.parseInt(event.target.value || "0", 10) })
            }
          />
        </Field>
      </div>

      <Field label="Publish state">
        <TogglePill
          checked={record.published}
          onChange={(next) => onChange({ ...record, published: next })}
          trueLabel="Published"
          falseLabel="Draft"
        />
      </Field>
    </div>
  );
}

function TempleConfigEditor({
  config,
  onChange
}: {
  config: TempleConfig;
  onChange: (config: TempleConfig) => void;
}) {
  return (
    <section className="editor-panel editor-stack">
      <EditorHeader
        title="Temple Contact"
        subtitle="These values feed call actions, WhatsApp messages, and the More section utility screens."
      />

      <div className="field-grid">
        <Field label="Phone number">
          <input
            className="field-input"
            value={config.phoneNumber}
            onChange={(event) => onChange({ ...config, phoneNumber: event.target.value })}
          />
        </Field>

        <Field label="WhatsApp number">
          <input
            className="field-input"
            value={config.whatsappNumber}
            onChange={(event) => onChange({ ...config, whatsappNumber: event.target.value })}
          />
        </Field>
      </div>

      <Field label="Address">
        <textarea
          className="field-textarea"
          rows={4}
          value={config.address}
          onChange={(event) => onChange({ ...config, address: event.target.value })}
        />
      </Field>

      <Field label="Temple timings">
        <textarea
          className="field-textarea"
          rows={4}
          value={config.timings}
          onChange={(event) => onChange({ ...config, timings: event.target.value })}
        />
      </Field>

      <Field label="Default WhatsApp support message">
        <textarea
          className="field-textarea"
          rows={3}
          value={config.supportMessage}
          onChange={(event) => onChange({ ...config, supportMessage: event.target.value })}
        />
      </Field>
    </section>
  );
}

function DonationConfigEditor({
  config,
  events,
  onChange
}: {
  config: DonationConfig;
  events: EventRecord[];
  onChange: (config: DonationConfig) => void;
}) {
  const donationEnabledEvents = events.filter((event) => event.donationEnabled).length;

  return (
    <section className="editor-panel editor-stack">
      <EditorHeader
        title="Donation Settings"
        subtitle="Manage the shared UPI defaults and optional 80G helper messaging used across the app."
      />

      <div className="field-grid">
        <Field label="Primary UPI link">
          <input
            className="field-input"
            value={config.primaryUpiLink}
            onChange={(event) => onChange({ ...config, primaryUpiLink: event.target.value })}
          />
        </Field>

        <Field label="QR image URL">
          <input
            className="field-input"
            value={config.qrImageUrl}
            onChange={(event) => onChange({ ...config, qrImageUrl: event.target.value })}
          />
        </Field>
      </div>

      <div className="field-grid">
        <Field label="80G WhatsApp number">
          <input
            className="field-input"
            value={config.eightyGWhatsappNumber}
            onChange={(event) => onChange({ ...config, eightyGWhatsappNumber: event.target.value })}
          />
        </Field>

        <Field label="80G template">
          <input
            className="field-input"
            value={config.eightyGTemplate}
            onChange={(event) => onChange({ ...config, eightyGTemplate: event.target.value })}
          />
        </Field>
      </div>

      <Field label="Helper description">
        <textarea
          className="field-textarea"
          rows={4}
          value={config.helperDescription}
          onChange={(event) => onChange({ ...config, helperDescription: event.target.value })}
        />
      </Field>

      <section className="callout-card">
        <p className="eyebrow">Current rollout</p>
        <h4>{donationEnabledEvents} donation-enabled events</h4>
        <p>
          The app only reveals the 80G helper after an event donation tap. Keep the
          wording supportive, clearly optional, and never part of the main donation
          path.
        </p>
      </section>
    </section>
  );
}

function ModerationEditor({
  comments,
  onChange
}: {
  comments: CommentRecord[];
  onChange: (comments: CommentRecord[]) => void;
}) {
  return (
    <section className="editor-panel editor-stack">
      <EditorHeader
        title="Comment Moderation"
        subtitle="Moderate blog conversation states before the Firebase-backed workflow is added."
      />

      <div className="moderation-list">
        {comments.map((comment) => (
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
                  onClick={() =>
                    onChange(
                      comments.map((item) =>
                        item.id === comment.id ? { ...item, status } : item
                      )
                    )
                  }
                >
                  {status}
                </button>
              ))}
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}

function ImageEditorRow({
  image,
  index,
  canDelete,
  onChange,
  onDelete,
  onFeature
}: {
  image: DarshanImage;
  index: number;
  canDelete: boolean;
  onChange: (image: DarshanImage) => void;
  onDelete: () => void;
  onFeature: () => void;
}) {
  return (
    <article className="image-row">
      <div className="image-row__header">
        <strong>Image {index + 1}</strong>
        <div className="image-row__actions">
          <button type="button" className="ghost-button" onClick={onFeature}>
            {image.isFeatured ? "Featured image" : "Set featured"}
          </button>
          {canDelete ? (
            <button type="button" className="ghost-button ghost-button--danger" onClick={onDelete}>
              Remove
            </button>
          ) : null}
        </div>
      </div>

      <div className="field-grid">
        <Field label="Image URL">
          <input
            className="field-input"
            value={image.imageUrl}
            onChange={(event) => onChange({ ...image, imageUrl: event.target.value })}
          />
        </Field>

        <Field label="Caption">
          <input
            className="field-input"
            value={image.caption}
            onChange={(event) => onChange({ ...image, caption: event.target.value })}
          />
        </Field>
      </div>
    </article>
  );
}

function EditorHeader({ title, subtitle }: { title: string; subtitle: string }) {
  return (
    <div className="panel-header panel-header--stacked">
      <div>
        <p className="eyebrow">Editor</p>
        <h3>{title}</h3>
        <p>{subtitle}</p>
      </div>
    </div>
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

function TogglePill({
  checked,
  onChange,
  trueLabel,
  falseLabel
}: {
  checked: boolean;
  onChange: (next: boolean) => void;
  trueLabel: string;
  falseLabel: string;
}) {
  return (
    <div className="segmented-control" role="group" aria-label={`${trueLabel} toggle`}>
      <button type="button" className={checked ? "is-active" : ""} onClick={() => onChange(true)}>
        {trueLabel}
      </button>
      <button type="button" className={!checked ? "is-active" : ""} onClick={() => onChange(false)}>
        {falseLabel}
      </button>
    </div>
  );
}

function StatCard({
  label,
  value,
  accent
}: {
  label: string;
  value: number;
  accent: "violet" | "cyan" | "gold";
}) {
  return (
    <article className={`stat-card stat-card--${accent}`}>
      <span>{label}</span>
      <strong>{value}</strong>
    </article>
  );
}

function EmptyEditorState({ message }: { message: string }) {
  return (
    <div className="empty-editor">
      <p className="eyebrow">No selection</p>
      <h3>Choose or create a record</h3>
      <p>{message}</p>
    </div>
  );
}

function reconcileFeaturedImage(images: DarshanImage[], featuredImageId: string) {
  return images.map((item, index) => ({
    ...item,
    isFeatured: item.id === featuredImageId,
    sortOrder: index + 1
  }));
}

function formatDateTime(value: string) {
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) {
    return value;
  }
  return date.toLocaleString();
}
