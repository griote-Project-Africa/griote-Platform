import type Lenis from "lenis"

let instance: Lenis | null = null

export function setSmoothScroller(lenis: Lenis | null) {
  instance = lenis
}

/** Back to the top of the page, instantly, whichever scroller is in charge. */
export function scrollToTop() {
  if (instance) instance.scrollTo(0, { immediate: true })
  else window.scrollTo({ top: 0 })
}
