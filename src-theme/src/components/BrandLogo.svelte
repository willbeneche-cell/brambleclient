<script lang="ts">
    import {BRAND_NAME} from "../theme/theme_config";

    /** Font size in px */
    export let size: number;
</script>

<span class="brand-logo" style="font-size: {size}px">
    <svg class="brand-mark" viewBox="0 0 24 24" aria-hidden="true">
        <path d="M4 20c4-8.5 9.5-13.2 16-15-1 7.2-5.3 13-13 15.1"/>
        <path d="M9.3 14.8c-2.5-.6-4-2.1-5.3-4.8 3-.1 5.5 1 6.9 3.4M14.2 10.1c.1-2.5 1.4-4.5 4-6.1 1 2.6.9 4.9-.8 7"/>
    </svg>
    <span>{BRAND_NAME}</span>
</span>

<style>
    .brand-logo {
        flex: 0 0 auto;
        display: inline-flex;
        align-items: center;
        gap: 0.34em;
        color: var(--text-color);
        font-weight: 600;
        letter-spacing: -0.035em;
        line-height: 1;
        white-space: nowrap;
    }

    .brand-mark {
        flex: 0 0 auto;
        width: 1em;
        height: 1em;
        color: var(--accent-color);
        fill: none;
        stroke: currentColor;
        stroke-width: 1.8;
        stroke-linecap: round;
        stroke-linejoin: round;
    }
</style>
