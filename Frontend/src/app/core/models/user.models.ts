/** Matches Spring Boot's UserResponse DTO */
export interface UserResponse {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  phone: string | null;
  address: string | null;
  role: string;
  enabled: boolean;
  createdAt: string;
  updatedAt: string;
}

/** Matches Spring Boot's UpdateProfileRequest DTO */
export interface UpdateProfileRequest {
  firstName?: string;
  lastName?: string;
  phone?: string;
  address?: string;
}
