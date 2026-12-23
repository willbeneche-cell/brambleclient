<script lang="ts">
    import type {Browser} from "../../integration/types.js";
    import {onMount} from "svelte";
    import {
        browserForceReload,
        browserGoBack,
        browserGoForward,
        browserNavigate,
        browserReload,
        getBrowser
    } from "../../integration/rest.js";
    import {listen} from "../../integration/ws";
    import type {BrowserUrlChangeEvent} from "../../integration/events";
    import {delay} from "../../integration/util";

    let browser: Browser;

    async function loadBrowser() {
        browser = await getBrowser();
    }

    onMount(async () => {
        await delay(250);
        await loadBrowser();
    });

    async function onKeyPress(event: KeyboardEvent) {
        if (event.key === "Enter") {
            await browserNavigate(browser.url);
        }
    }

    async function handleGo() {
        await browserNavigate(browser.url);
    }

    async function handleBack() {
        await browserGoBack();
    }

    async function handleForward() {
        await browserGoForward();
    }

    async function handleReload() {
        await browserReload();
    }

    async function handleForceReload() {
        await browserForceReload();
    }

    listen("browserUrlChange", (e: BrowserUrlChangeEvent) => {
        browser.url = e.url;
    });
</script>

{#if browser}
    <div class="browser-controls glass">
        <button type="button" class="icon" title="Back" aria-label="Back" on:click={handleBack}>
            <img src="img/menu/icon-back.svg" alt="">
        </button>
        <button type="button" class="icon forward" title="Forward" aria-label="Forward" on:click={handleForward}>
            <img src="img/menu/icon-back.svg" alt="">
        </button>
        <button type="button" class="icon" title="Reload" aria-label="Reload" on:click={handleReload}>
            <img src="img/menu/icon-refresh.svg" alt="">
        </button>
        <input id="url" bind:value={browser.url} on:keypress={onKeyPress} placeholder="Enter URL" aria-label="URL"
               spellcheck="false"/>
        <button type="button" class="go" on:click={handleGo}>Go</button>
        <button type="button" on:click={handleForceReload}>Force Reload</button>
    </div>
{/if}

<style lang="scss">
  .browser-controls {
    position: fixed;
    bottom: 10px;
    left: 10px;
    right: 10px;
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 6px;
    padding: 8px;
    background-color: var(--glass-content-color);
  }

  input, button {
    height: 36px;
    border-radius: 7px;
    color: var(--menu-text-color);
    font-family: "Inter", sans-serif;
    font-size: 14px;
  }

  input {
    flex: 1 1 160px;
    min-width: 0;
    padding: 0 10px;
    border: solid 1px var(--control-border-color);
    background-color: var(--surface-sunken-color);

    &::placeholder {
      color: var(--menu-text-dimmed-color);
    }

    &:focus {
      border-color: var(--accent-color);
    }
  }

  button {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 0 14px;
    border: none;
    background-color: var(--menu-button-secondary-background-color);
    font-weight: 500;
    cursor: pointer;
    transition: background-color .12s ease;

    &:hover {
      background-color: var(--menu-button-secondary-hover-background-color);
    }

    &.icon {
      width: 36px;
      padding: 0;
    }

    &.go {
      background-color: var(--menu-button-background-color);

      &:hover {
        background-color: var(--menu-button-hover-background-color);
      }
    }

    img {
      width: 16px;
      height: 16px;
    }
  }

  .forward img {
    transform: scaleX(-1);
  }
</style>
