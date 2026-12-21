// ── Enums ─────────────────────────────────────────────────────────────────────
export type PetType       = 'DOG' | 'CAT' | 'BIRD' | 'RABBIT' | 'OTHER';
export type PetGender     = 'MALE' | 'FEMALE';
export type PetStatus     = 'AVAILABLE' | 'PENDING' | 'ADOPTED';
export type AdoptionStatus = 'PENDING' | 'APPROVED' | 'REJECTED';

// ── Pet ───────────────────────────────────────────────────────────────────────
/** Mirrors PetResponse from the backend */
export interface Pet {
  id: number;
  name: string;
  type: PetType;
  breed?: string;
  ageMonths?: number;
  gender: PetGender;
  description?: string;
  imageUrl?: string;
  status: PetStatus;
  shelterId: number;
  createdAt: string;
  updatedAt: string;
}

/** Spring Page<T> wrapper */
export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;   // current page (0-indexed)
  size: number;
  first: boolean;
  last: boolean;
}

/** Mirrors CreatePetRequest DTO */
export interface CreatePetRequest {
  name: string;
  type: PetType;
  breed?: string;
  ageMonths?: number;
  gender: PetGender;
  description?: string;
}

/** Mirrors UpdatePetRequest DTO — all fields optional */
export interface UpdatePetRequest {
  name?: string;
  type?: PetType;
  breed?: string;
  ageMonths?: number;
  gender?: PetGender;
  description?: string;
}

// ── Adoption Request ──────────────────────────────────────────────────────────
/** Mirrors AdoptionRequestResponse from the backend */
export interface AdoptionRequest {
  id: number;
  petId: number;
  petName: string;
  applicantId: number;
  message?: string;
  status: AdoptionStatus;
  createdAt: string;
  updatedAt: string;
}

/** Mirrors CreateAdoptionRequest DTO */
export interface CreateAdoptionRequest {
  petId: number;
  message?: string;
}

// ── Error ─────────────────────────────────────────────────────────────────────
export interface ApiError {
  status: number;
  error: string;
  message: string;
  fieldErrors?: Record<string, string>;
}
