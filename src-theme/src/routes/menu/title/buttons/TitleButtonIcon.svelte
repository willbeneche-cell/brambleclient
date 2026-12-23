<script lang="ts">
    export let icon: string;

    $: iconPath = `img/menu/icon-${icon}.svg`;
</script>

<span
        class="title-button-icon"
        aria-hidden="true"
        style={`mask-image: url('${location.origin}${location.pathname}/${iconPath}');`}
></span>

<style>
    .title-button-icon {
        display: block;
        width: 100%;
        height: 100%;
        background-color: currentColor;
        mask-position: center;
        mask-repeat: no-repeat;
        mask-size: contain;
    }
</style>
