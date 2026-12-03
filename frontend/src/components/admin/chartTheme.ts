/** The Foundation's palette only: ink for the main series, terracotta for what needs the eye. */
export const C = {
  ink: "#111318",
  accent: "#d9552b",
  deep: "#b4411c",
  soft: "#f3c3b1",
  muted: "#9a9ca3",
  grid: "#e9e7e2",
}

export const axisTick = { fontSize: 11, fill: "#62656d" }

export const tooltipStyle = { borderRadius: 12, border: "none", boxShadow: "0 12px 30px -12px rgba(17,19,24,.35)", fontSize: 12 }

export const fmtDay = (day: string) => {
  const date = new Date(day)
  return Number.isNaN(date.getTime()) ? day?.slice(5) : date.toLocaleDateString("fr-FR", { day: "numeric", month: "short" })
}

export const number = (value: number) => value.toLocaleString("fr-FR")
