import { EDIT_MODE } from "./content"

/** The attribute that makes an element editable in the preview of the back office; nothing elsewhere. */
export const editable = (key: string) => (EDIT_MODE ? { "data-site-field": key } : {})
