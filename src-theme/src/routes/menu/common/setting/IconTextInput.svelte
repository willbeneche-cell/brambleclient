<script lang="ts">
    export let icon: string;
    export let title: string;
    export let type = "text";
    export let value = "";
    export let maxLength: number | null = null;
    export let pattern: string | null = null;
</script>

<div class="icon-text-input">
    <div class="icon">
        <img src="img/menu/icon-{icon}.svg" alt="">
    </div>
    {#if type === "text"}
        <input {pattern} aria-label={title} maxlength={maxLength} class="input" spellcheck="false" type="text" placeholder={title} bind:value={value} autocomplete="off">
    {:else if type === "password"}
        <input {pattern} aria-label={title} maxlength={maxLength} class="input" type="password" placeholder={title} bind:value={value} autocomplete="off">
    {/if}
    <div class="button-container">
        <slot />
    </div>
</div>

<style lang="scss">

  .icon-text-input {
    display: grid;
    grid-template-columns: max-content 1fr max-content;
  }

  .icon {
    height: 64px;
    width: 64px;
    background-color: var(--menu-input-icon-background-color);
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 8px 0 0 8px;
  }

  .input {
    color: var(--menu-text-color);
    font-family: "Inter", sans-serif;
    font-size: 20px;
    background-color: var(--menu-input-background-color);
    border: solid 1px var(--control-border-color);
    padding: 0 20px 0 18px;
    border-radius: 0 8px 8px 0;
    width: 100%;

    &::placeholder {
      color: var(--menu-text-dimmed-color);
    }

    &:focus {
      border-color: var(--accent-color);
      box-shadow: 0 0 0 3px var(--accent-glow-color);
    }

    &:invalid {
      border: solid 2px var(--menu-input-error-border-color);
    }
  }

  .button-container {
    display: flex;
    align-items: center;
  }
</style>
