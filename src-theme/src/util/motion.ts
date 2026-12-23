const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

/** Duration in ms for a transition that moves or resizes something, none if the user asked for reduced motion */
export function motion(duration: number): number {
    return reducedMotion ? 0 : duration;
}
