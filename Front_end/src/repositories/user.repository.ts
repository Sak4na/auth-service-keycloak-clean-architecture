export interface UserEntity {
  id: string;
  email: string;
  name: string;
}

export async function fetchUserByEmail(email: string): Promise<UserEntity | null> {
  return { id: 'user-1', email, name: 'Sales User' };
}
