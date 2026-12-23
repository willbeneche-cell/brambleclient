<script lang="ts">
    import BrandLogo from "../../../components/BrandLogo.svelte";
</script>

<div class="watermark">
    <BrandLogo size={28}/>
</div>

<style>
    .watermark {
        --text-color: var(--hud-text-color);
        --accent-color: var(--hud-accent-color);

        padding: 11px 14px 13px;
        border-left: solid 4px var(--accent-color);
        background-color: var(--watermark-background-color);
    }
</style>
