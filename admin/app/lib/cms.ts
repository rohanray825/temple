export type CMSSection =
  | "dashboard"
  | "darshans"
  | "events"
  | "videos"
  | "lectures"
  | "blogs"
  | "contact"
  | "donations"
  | "moderation";

export type ModerationStatus = "visible" | "flagged" | "hidden";

export interface DarshanImage {
  id: string;
  imageUrl: string;
  caption: string;
  isFeatured: boolean;
  sortOrder: number;
}

export interface DarshanRecord {
  id: string;
  title: string;
  date: string;
  description: string;
  published: boolean;
  featuredImageId: string;
  images: DarshanImage[];
}

export interface EventRecord {
  id: string;
  title: string;
  eventDateTime: string;
  venue: string;
  coverImageUrl: string;
  description: string;
  donationEnabled: boolean;
  upiLink: string;
  published: boolean;
}

export interface MediaRecord {
  id: string;
  title: string;
  youtubeUrl: string;
  thumbnailUrl: string;
  publishedAt: string;
  published: boolean;
}

export interface BlogRecord {
  id: string;
  title: string;
  authorName: string;
  coverImageUrl: string;
  excerpt: string;
  body: string;
  publishedAt: string;
  published: boolean;
  likeCount: number;
  commentCount: number;
}

export interface TempleConfig {
  phoneNumber: string;
  whatsappNumber: string;
  address: string;
  timings: string;
  supportMessage: string;
}

export interface DonationConfig {
  primaryUpiLink: string;
  qrImageUrl: string;
  eightyGWhatsappNumber: string;
  eightyGTemplate: string;
  helperDescription: string;
}

export interface CommentRecord {
  id: string;
  blogId: string;
  blogTitle: string;
  userName: string;
  text: string;
  createdAt: string;
  status: ModerationStatus;
}

export interface CMSState {
  darshans: DarshanRecord[];
  events: EventRecord[];
  videos: MediaRecord[];
  lectures: MediaRecord[];
  blogs: BlogRecord[];
  templeConfig: TempleConfig;
  donationConfig: DonationConfig;
  comments: CommentRecord[];
}

export interface SectionMeta {
  id: CMSSection;
  label: string;
  eyebrow: string;
  description: string;
}

export const sectionMeta: SectionMeta[] = [
  {
    id: "dashboard",
    label: "Overview",
    eyebrow: "Command center",
    description: "Review publishing health, counts, and the Home slider mix."
  },
  {
    id: "darshans",
    label: "Daily Darshans",
    eyebrow: "Featured daily image",
    description: "Manage multi-image darshans and mark exactly one featured image."
  },
  {
    id: "events",
    label: "Events",
    eyebrow: "Social content",
    description: "Publish upcoming events and donation-enabled festival updates."
  },
  {
    id: "videos",
    label: "Videos",
    eyebrow: "Media content",
    description: "Curate the latest temple videos surfaced in the Media section."
  },
  {
    id: "lectures",
    label: "Daily Lectures",
    eyebrow: "Study content",
    description: "Manage Srimad Bhagavatam lecture entries and their publish timing."
  },
  {
    id: "blogs",
    label: "Blogs",
    eyebrow: "Social content",
    description: "Create long-form updates with author, body, and engagement counters."
  },
  {
    id: "contact",
    label: "Temple Contact",
    eyebrow: "Utility settings",
    description: "Update phone, WhatsApp, address, timings, and the support prompt."
  },
  {
    id: "donations",
    label: "Donation Settings",
    eyebrow: "UPI and 80G",
    description: "Manage temple donation defaults and the optional 80G receipt helper."
  },
  {
    id: "moderation",
    label: "Comment Moderation",
    eyebrow: "Community safety",
    description: "Review blog comments and change visibility state."
  }
];

export const initialCMSState: CMSState = {
  darshans: [
    {
      id: "darshan-2026-04-17",
      title: "Mangala Darshan",
      date: "2026-04-17",
      description:
        "Morning darshan gallery for Sri Sri Radha Gokulananda with one featured image for the Home hero and wallpaper actions.",
      published: true,
      featuredImageId: "darshan-image-1",
      images: [
        {
          id: "darshan-image-1",
          imageUrl:
            "https://images.unsplash.com/photo-1519834022362-c58b5f2d5b70?auto=format&fit=crop&w=1200&q=80",
          caption: "Featured altar image",
          isFeatured: true,
          sortOrder: 1
        },
        {
          id: "darshan-image-2",
          imageUrl:
            "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=1200&q=80",
          caption: "Flower decoration close-up",
          isFeatured: false,
          sortOrder: 2
        }
      ]
    }
  ],
  events: [
    {
      id: "event-gaura-purnima",
      title: "Gaura Purnima Maha Utsav",
      eventDateTime: "2026-04-20T18:30",
      venue: "Sri Gokul Dham Main Hall",
      coverImageUrl:
        "https://images.unsplash.com/photo-1517457373958-b7bdd4587205?auto=format&fit=crop&w=1200&q=80",
      description:
        "Festival evening with kirtan, class, prasadam, and a donation-enabled seva drive.",
      donationEnabled: true,
      upiLink: "upi://pay?pa=srigokuldham@oksbi&pn=Sri%20Gokul%20Dham",
      published: true
    },
    {
      id: "event-sunday-feast",
      title: "Sunday Feast Program",
      eventDateTime: "2026-04-21T16:30",
      venue: "Temple Courtyard",
      coverImageUrl:
        "https://images.unsplash.com/photo-1511578314322-379afb476865?auto=format&fit=crop&w=1200&q=80",
      description:
        "Weekly gathering with kirtan, Bhagavatam reflections, and prasadam for the community.",
      donationEnabled: false,
      upiLink: "",
      published: true
    }
  ],
  videos: [
    {
      id: "video-1",
      title: "Temple Highlights Reel",
      youtubeUrl: "https://www.youtube.com/watch?v=abcdef12345",
      thumbnailUrl:
        "https://images.unsplash.com/photo-1492691527719-9d1e07e534b4?auto=format&fit=crop&w=1200&q=80",
      publishedAt: "2026-04-15",
      published: true
    }
  ],
  lectures: [
    {
      id: "lecture-1",
      title: "Srimad Bhagavatam Class 7.5.23",
      youtubeUrl: "https://www.youtube.com/watch?v=12345abcdef",
      thumbnailUrl:
        "https://images.unsplash.com/photo-1488190211105-8b0e65b80b4e?auto=format&fit=crop&w=1200&q=80",
      publishedAt: "2026-04-16",
      published: true
    }
  ],
  blogs: [
    {
      id: "blog-1",
      title: "How We Prepared for the Festival Weekend",
      authorName: "Temple Communications",
      coverImageUrl:
        "https://images.unsplash.com/photo-1470115636492-6d2b56f9146d?auto=format&fit=crop&w=1200&q=80",
      excerpt:
        "A behind-the-scenes update from the seva teams organizing decor, prasadam, and volunteer coordination.",
      body:
        "The temple teams prepared the altar flowers, volunteer scheduling, prasadam distribution, and guest coordination so the entire weekend could feel welcoming and joyful.",
      publishedAt: "2026-04-14",
      published: true,
      likeCount: 34,
      commentCount: 6
    }
  ],
  templeConfig: {
    phoneNumber: "+91 98765 43210",
    whatsappNumber: "+91 98765 43210",
    address: "Sri Gokul Dham, Temple Road, Kolkata, West Bengal",
    timings: "Mangala Arati 4:30 AM, Darshan 7:00 AM - 12:00 PM, Evening 4:30 PM - 8:30 PM",
    supportMessage: "Hare Krishna. I would like to know more about Sri Gokul Dham."
  },
  donationConfig: {
    primaryUpiLink: "upi://pay?pa=srigokuldham@oksbi&pn=Sri%20Gokul%20Dham",
    qrImageUrl:
      "https://images.unsplash.com/photo-1556740749-887f6717d7e4?auto=format&fit=crop&w=900&q=80",
    eightyGWhatsappNumber: "+91 98765 43210",
    eightyGTemplate: "I want an 80g receipt",
    helperDescription:
      "This helper stays optional. Show it only after an event donation tap or as a secondary support card in the Donate screen."
  },
  comments: [
    {
      id: "comment-1",
      blogId: "blog-1",
      blogTitle: "How We Prepared for the Festival Weekend",
      userName: "Rohan",
      text: "Beautiful update. Please share the volunteer schedule for the next festival too.",
      createdAt: "2026-04-15 09:20",
      status: "visible"
    },
    {
      id: "comment-2",
      blogId: "blog-1",
      blogTitle: "How We Prepared for the Festival Weekend",
      userName: "Madhavi",
      text: "Wonderful seva. The flower arrangements looked amazing.",
      createdAt: "2026-04-15 10:15",
      status: "flagged"
    }
  ]
};

export const localStorageKey = "sri-gokul-dham-admin-cms";

export function createId(prefix: string): string {
  return `${prefix}-${Math.random().toString(36).slice(2, 9)}`;
}

export function createBlankDarshan(): DarshanRecord {
  const imageId = createId("darshan-image");
  return {
    id: createId("darshan"),
    title: "New Darshan",
    date: new Date().toISOString().slice(0, 10),
    description: "",
    published: false,
    featuredImageId: imageId,
    images: [
      {
        id: imageId,
        imageUrl: "",
        caption: "",
        isFeatured: true,
        sortOrder: 1
      }
    ]
  };
}

export function createBlankEvent(): EventRecord {
  return {
    id: createId("event"),
    title: "New Event",
    eventDateTime: new Date().toISOString().slice(0, 16),
    venue: "",
    coverImageUrl: "",
    description: "",
    donationEnabled: false,
    upiLink: "",
    published: false
  };
}

export function createBlankMedia(prefix: "video" | "lecture"): MediaRecord {
  return {
    id: createId(prefix),
    title: prefix === "video" ? "New Video" : "New Lecture",
    youtubeUrl: "",
    thumbnailUrl: "",
    publishedAt: new Date().toISOString().slice(0, 10),
    published: false
  };
}

export function createBlankBlog(): BlogRecord {
  return {
    id: createId("blog"),
    title: "New Blog Post",
    authorName: "",
    coverImageUrl: "",
    excerpt: "",
    body: "",
    publishedAt: new Date().toISOString().slice(0, 10),
    published: false,
    likeCount: 0,
    commentCount: 0
  };
}
