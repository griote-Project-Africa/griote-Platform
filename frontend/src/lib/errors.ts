interface ApiErrorShape {
  response?: { data?: { message?: string; code?: string; details?: { field: string; message: string }[] } }
}

/** What the API said went wrong, or the fallback when it said nothing readable. */
export function apiMessage(error: unknown, fallback: string): string {
  return (error as ApiErrorShape)?.response?.data?.message || fallback
}

export function apiCode(error: unknown): string | undefined {
  return (error as ApiErrorShape)?.response?.data?.code
}

export function apiDetails(error: unknown): { field: string; message: string }[] | undefined {
  return (error as ApiErrorShape)?.response?.data?.details
}
