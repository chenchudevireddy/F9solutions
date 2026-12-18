export type ProjectStatus = 'DRAFT' | 'PUBLISHED' | 'ARCHIVED';

export interface Project {
  id: number;
  title: string;
  slug: string;
  shortDescription: string;
  fullDescription?: string;
  category: string;
  tags: string[];
  clientName?: string;
  clientUrl?: string;
  projectUrl?: string;
  githubUrl?: string;
  coverImageUrl?: string;
  imageUrls: string[];
  techStack: string[];
  status: ProjectStatus;
  featured: boolean;
  sortOrder: number;
  startDate?: string;
  endDate?: string;
  createdAt: string;
  updatedAt: string;
}

export interface Testimonial {
  id: number;
  clientName: string;
  clientRole: string;
  clientCompany: string;
  clientAvatarUrl?: string;
  text: string;
  rating: number;
  featured: boolean;
  active: boolean;
  projectId?: number;
  createdAt: string;
}
