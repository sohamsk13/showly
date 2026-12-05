/** posterTheme is stored as "hueA,hueB" and rendered as synthetic poster art. */
export function posterStyle(theme: string | undefined): React.CSSProperties {
  const [a, b] = (theme || '220,280').split(',').map((x) => Number(x.trim()))
  return {
    background: `linear-gradient(155deg, hsl(${a} 65% 26%) 0%, hsl(${b} 70% 14%) 58%, #0b0b12 100%)`,
  }
}
export function accentColor(theme: string | undefined): string {
  const [a] = (theme || '220').split(',')
  return `hsl(${Number(a.trim())} 80% 65%)`
}
