export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface UserResponse {
  id: string;
  name: string;
  username: string;
  role: 'ADMIN' | 'OPERATOR';
  status: 'PENDING' | 'ACTIVE' | 'DELETED';
  organizationId: string;
}

export interface InvitationResponse {
  id: string;
  token: string;
  validUntil: string;
}

export interface SubmissionResponse {
  name: string;
  result: 'SUCCESS' | 'VALIDATION_ERROR' | 'REGISTRATION_ERROR';
  submittedAt: string;
}

export interface LoginResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  mustChangePassword: boolean;
  user: { id: string; username: string; name: string; role: 'ADMIN' | 'OPERATOR' };
  org: { id: string; name: string };
}

export interface OrgCreateResponse {
  id: string;
  name: string;
  username: string;
}

export interface UserCreateResponse {
  id: string;
  username: string;
  password: string;
}
