<script>
    import BrandLogo from "../../components/BrandLogo.svelte";
    import {fade} from 'svelte/transition';
</script>

<div class="watermark" in:fade={{ duration: 100 }} out:fade={{ duration: 100 }}>
    <BrandLogo size={32}/>
</div>

<style>
    .watermark {
        position: absolute;
        bottom: 15px;
        right: 15px;
        opacity: 0.6;
    }
</style>
