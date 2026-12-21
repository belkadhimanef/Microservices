// ── Enums ────────────────────────────────────────────────────────────────────

export type PetType    = 'DOG' | 'CAT' | 'BIRD' | 'RABBIT' | 'OTHER';
export type PetGender  = 'MALE' | 'FEMALE';
export type PetStatus  = 'AVAILABLE' | 'PENDING' | 'ADOPTED';
export type AdoptionStatus = 'PENDING' | 'APPROVED' | 'REJECTED';

// ── Pet ──────────────────────────────────────────────────────────────────────

/** Matches PetResponse from the backend */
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

/** Paginated response wrapper */
export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;      // current page (0-indexed)
  size: number;
  last: boolean;
  first: boolean;
}

/** Matches CreatePetRequest DTO */
export interface CreatePetRequest {
  name: string;
  type: PetType;
  breed?: string;
  ageMonths?: number;
  gender: PetGender;
  description?: string;
}

/** Matches UpdatePetRequest DTO (all optional) */
export interface UpdatePetRequest {
  name?: string;
  type?: PetType;
  breed?: string;
  ageMonths?: number;
  gender?: PetGender;
  description?: string;
}

// ── Adoption Request ─────────────────────────────────────────────────────────

/** Matches AdoptionRequestResponse from the backend */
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

/** Matches CreateAdoptionRequest DTO */
export interface CreateAdoptionRequest {
  petId: number;
  message?: string;
}

// ── Error ────────────────────────────────────────────────────────────────────

/** Matches ErrorResponse from the backend */
export interface ApiError {
  status: number;
  error: string;
  message: string;
  path: string;
  timestamp: string;
  fieldErrors?: Record<string, string>;
}
