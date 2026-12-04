/**
 * Splits a title written with `*accented words*` into its clean text and the words to colour,
 * punctuation stuck to them included.
 */
export function readAccent(value: string): { text: string; emphasis: string[] } {
  let text = ""
  const ranges: [number, number][] = []
  value.replace(/\s+/g, " ").trim().split(/\*([^*]+)\*/g).forEach((part, index) => {
    if (index % 2 === 1) ranges.push([text.length, text.length + part.length])
    text += part
  })
  const emphasis: string[] = []
  let start = 0
  for (const word of text.split(" ")) {
    const end = start + word.length
    if (ranges.some(([from, to]) => from < end && to > start)) emphasis.push(word)
    start = end + 1
  }
  return { text, emphasis }
}
