import axios from 'axios';
import type { AxiosRequestConfig } from 'axios';

const apiClient = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export interface AxiosResponseWrapper<R> {
  data: R;
  status: number;
}

export async function axiosPost<T, R>(
  path: string,
  body: T,
  config?: AxiosRequestConfig,
): Promise<AxiosResponseWrapper<R>> {
  const response = await apiClient.post<R>(path, body, config);
  return {
    data: response.data,
    status: response.status,
  };
}
