import type {
  OrgCreateResponse,
  LoginResponse,
  InvitationResponse,
  UserResponse,
  UserCreateResponse,
  PagedResponse,
  SubmissionResponse,
} from '../types/api';

export class ApiError extends Error {
  constructor(public readonly status: number, message?: string) {
    super(message ?? `HTTP ${status}`);
    this.name = 'ApiError';
  }
}

type AuthFetch = (input: RequestInfo, init?: RequestInit) => Promise<Response>;

async function expectOk(res: Response): Promise<Response> {
  if (!res.ok) throw new ApiError(res.status);
  return res;
}

// Public endpoints

export async function createOrganization(body: {
  name: string;
  organizationAdmin: { name: string; password: string };
}): Promise<OrgCreateResponse> {
  const res = await fetch('/api/v1/organizations', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });
  await expectOk(res);
  return res.json();
}

export async function login(credentials: {
  username: string;
  password: string;
}): Promise<LoginResponse> {
  const res = await fetch('/api/v1/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(credentials),
  });
  await expectOk(res);
  return res.json();
}

export async function changePassword(
  userId: string,
  token: string,
  password: string,
): Promise<void> {
  const res = await fetch(`/api/v1/users/${userId}/change-password`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify({ password }),
  });
  await expectOk(res);
}

export async function registerAthlete(
  token: string,
  body: { firstName: string; lastName: string; dateOfBirth: string; email: string },
): Promise<void> {
  const res = await fetch('/api/v1/register', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify(body),
  });
  await expectOk(res);
}

// Authenticated endpoints

export const invitationApi = {
  get: async (authFetch: AuthFetch): Promise<InvitationResponse | null> => {
    const res = await authFetch('/api/v1/invitations');
    if (res.status === 404) return null;
    await expectOk(res);
    return res.json();
  },
  create: async (authFetch: AuthFetch): Promise<void> => {
    const res = await authFetch('/api/v1/invitations', { method: 'POST' });
    await expectOk(res);
  },
  revoke: async (authFetch: AuthFetch, id: string): Promise<void> => {
    const res = await authFetch(`/api/v1/invitations/${id}`, { method: 'DELETE' });
    await expectOk(res);
  },
};

export const usersApi = {
  list: async (
    authFetch: AuthFetch,
    page: number,
  ): Promise<PagedResponse<UserResponse>> => {
    const res = await authFetch(`/api/v1/users?page=${page}&size=20&sort=name,asc`);
    await expectOk(res);
    return res.json();
  },
  create: async (
    authFetch: AuthFetch,
    body: { name: string; role: string },
  ): Promise<UserCreateResponse> => {
    const res = await authFetch('/api/v1/users', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    });
    await expectOk(res);
    return res.json();
  },
  resetPassword: async (authFetch: AuthFetch, userId: string): Promise<UserCreateResponse> => {
    const res = await authFetch(`/api/v1/users/${userId}/reset-password`, { method: 'POST' });
    await expectOk(res);
    return res.json();
  },
  delete: async (authFetch: AuthFetch, userId: string): Promise<void> => {
    const res = await authFetch(`/api/v1/users/${userId}`, { method: 'DELETE' });
    await expectOk(res);
  },
};

export const submissionsApi = {
  list: async (
    authFetch: AuthFetch,
    page: number,
  ): Promise<PagedResponse<SubmissionResponse>> => {
    const res = await authFetch(
      `/api/v1/submissions?page=${page}&size=20&sort=submittedAt,desc`,
    );
    await expectOk(res);
    return res.json();
  },
};
