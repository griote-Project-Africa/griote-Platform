const MAX_SIDE = 2400
const HEAVY = 1_500_000

/**
 * A photo straight from a phone is far larger than any screen needs: it is scaled down and
 * recompressed before being sent. Small pictures and animations go as they are.
 */
export async function prepareImage(file: File): Promise<File> {
  if (!/^image\/(jpeg|png|webp)$/.test(file.type)) return file
  const bitmap = await createImageBitmap(file, { imageOrientation: "from-image" })
  const scale = Math.min(1, MAX_SIDE / Math.max(bitmap.width, bitmap.height))
  if (scale === 1 && file.size <= HEAVY) return file
  const canvas = document.createElement("canvas")
  canvas.width = Math.round(bitmap.width * scale)
  canvas.height = Math.round(bitmap.height * scale)
  canvas.getContext("2d")!.drawImage(bitmap, 0, 0, canvas.width, canvas.height)
  const blob = await new Promise<Blob | null>((resolve) => canvas.toBlob(resolve, "image/webp", 0.85))
  if (!blob || blob.size >= file.size) return file
  const extension = blob.type === "image/webp" ? "webp" : "png"
  return new File([blob], file.name.replace(/\.[^.]*$/, "") + "." + extension, { type: blob.type })
}
