import {type Writable, writable} from "svelte/store";

export const os: Writable<string | null> = writable<string | null>(null);

export const highlightModuleName: Writable<string | null> = writable(null);

export const scaleFactor: Writable<number> = writable(2);

export const snappingEnabled: Writable<boolean> = writable(true);

export const gridSize: Writable<number> = writable(10);
