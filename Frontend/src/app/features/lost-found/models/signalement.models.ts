// Mirrors the backend enums exactly
export type TypeSignalement = 'LOST' | 'FOUND';
export type StatutSignalement = 'OPEN' | 'CLOSED';

export interface LocalisationResponse {
  id: number;
  adresse: string;
  latitude: number | null;
  longitude: number | null;
}

export interface PhotoResponse {
  id: number;
  url: string;
  dateAjout: string;
}

// What the backend returns for a report
export interface SignalementResponse {
  id: number;
  utilisateurId: number;
  nomAnimal: string;
  espece: string;
  description: string;
  type: TypeSignalement;
  dateSignalement: string;
  statut: StatutSignalement;
  contact: string;
  localisation: LocalisationResponse | null;
  photos: PhotoResponse[];
}

// Spring Page wrapper
export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;      // current page index (0-based)
  size: number;
}

// Payload for creating a report — mirrors CreateSignalementRequest
export interface CreateSignalementRequest {
  nomAnimal: string;
  espece: string;
  description: string;
  type: TypeSignalement;
  contact: string;
  localisation: {
    adresse: string;
    latitude: number | null;
    longitude: number | null;
  };
}

// Payload for updating — all fields optional
export interface UpdateSignalementRequest {
  nomAnimal?: string;
  espece?: string;
  description?: string;
  type?: TypeSignalement;
  contact?: string;
  localisation?: {
    adresse: string;
    latitude: number | null;
    longitude: number | null;
  };
}

// Query params for filtering
export interface SignalementFilter {
  type?: TypeSignalement;
  espece?: string;
  statut?: StatutSignalement;
  keyword?: string;
  page?: number;
  size?: number;
}
