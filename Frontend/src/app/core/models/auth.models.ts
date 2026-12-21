/** Matches Spring Boot's RegisterRequest DTO */
export interface RegisterRequest {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  role: 'USER' | 'SHELTER' | 'VETERINARIAN';
  phone?: string;
  address?: string;
}

/** Matches Spring Boot's LoginRequest DTO */
export interface LoginRequest {
  email: string;
  password: string;
}

/** Matches Spring Boot's AuthResponse DTO */
export interface AuthResponse {
  token: string;
  tokenType: string;
  userId: number;
  email: string;
  firstName: string;
  lastName: string;
  role: string;
}
