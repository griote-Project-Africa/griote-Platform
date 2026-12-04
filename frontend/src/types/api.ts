/** The shape of a failed axios call, as far as the screens read it. */
export interface ApiError {
  response?: { data?: { error?: string; message?: string } }
}
