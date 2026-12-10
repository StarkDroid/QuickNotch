<script lang="ts">
	import Icon from './Icon.svelte';
	import { latest } from '$data/releases';
	import { chrome, site } from '$data/site';

	/**
	 * The header capsule; scroll state is one rAF-batched listener and CSS
	 * transitions. The version chip reads the committed changelog feed.
	 */
	let scrolled = $state(false);
	let progress = $state(0);

	$effect(() => {
		let frame = 0;
		const update = () => {
			frame = 0;
			// A small threshold: the notch should be compact at the very top and
			// open as soon as the page starts moving, not a few pixels later.
			scrolled = window.scrollY > 10;
			const max = document.documentElement.scrollHeight - window.innerHeight;
			progress = max > 0 ? Math.min(1, window.scrollY / max) : 0;
		};
		const onScroll = () => {
			if (!frame) frame = requestAnimationFrame(update);
		};
		update();
		window.addEventListener('scroll', onScroll, { passive: true });
		window.addEventListener('resize', onScroll);
		return () => {
			if (frame) cancelAnimationFrame(frame);
			window.removeEventListener('scroll', onScroll);
			window.removeEventListener('resize', onScroll);
		};
	});
</script>

<a class="skip-link" href="#main">{chrome.skip}</a>

<header class="nav" class:scrolled>
	<div class="nav__pill">
		<a class="brand" href={site.homePath} aria-label={site.homeLabel}>
			<span class="brand__mark"><Icon name="logo" size={18} /></span>
			<span class="brand__name">{site.name}</span>
		</a>

		<div class="nav__links">
			<a class="nav__version mono" href={site.changelogPath}>v{latest}</a>
			<a class="buy" href={site.downloadPath}>
				<Icon name="download" size={15} />
				<span>{chrome.download}</span>
			</a>
		</div>

		<span class="nav__progress" style:transform="scaleX({progress})" aria-hidden="true"></span>
	</div>
</header>

<style>
	.nav {
		position: sticky;
		top: 0;
		z-index: 100;
		/* Flush with the top edge, like the notch: no gap, no floating padding.
		   The wrapper keeps a fixed height so opening never shifts the page. */
		height: var(--header-h);
		pointer-events: none;
	}

	/* The notch itself, at the app's exact geometry: square top corners flush
	   with the edge, only the bottom corners rounded (13px collapsed, 30px
	   expanded — the app's own radii at 1x scale), solid black body with the
	   app's hairline rim. Hovering expands it like the app's hover expansion,
	   with the same springy overshoot easing instead of a scroll morph. */
	.nav__pill {
		position: relative;
		pointer-events: auto;
		display: flex;
		align-items: center;
		gap: 0.7rem;
		width: min(92%, 340px);
		height: 34px;
		margin-inline: auto;
		padding: 0 0.4rem 0 0.8rem;
		border-radius: 0 0 13px 13px;
		border: 1px solid rgb(255 255 255 / 0.12);
		border-top: none;
		background: #000;
		box-shadow:
			inset 0 -1px 0 rgb(255 255 255 / 0.05),
			0 12px 28px -18px rgb(0 0 0 / 0.85);
		color: var(--on-dark);
		overflow: hidden;
		transition:
			width 500ms cubic-bezier(0.34, 1.4, 0.64, 1),
			height 500ms cubic-bezier(0.34, 1.4, 0.64, 1),
			border-radius 500ms cubic-bezier(0.34, 1.4, 0.64, 1),
			padding 500ms cubic-bezier(0.34, 1.4, 0.64, 1),
			box-shadow 360ms var(--ease-out);
	}

	/* Hover expansion, mirroring the app: the pill grows taller and wider with
	   the bottom corners opening to the expanded radius. */
	@media (hover: hover) {
		.nav__pill:hover {
			width: min(94%, 480px);
			height: 84px;
			border-radius: 0 0 30px 30px;
		}
	}

	.nav.scrolled .nav__pill {
		box-shadow:
			inset 0 -1px 0 rgb(255 255 255 / 0.05),
			0 16px 32px -18px rgb(0 0 0 / 0.9);
	}

	.brand {
		display: inline-flex;
		align-items: center;
		gap: 0.6rem;
		flex: none;
		color: var(--on-dark);
		font-family: var(--font-display);
		font-weight: 700;
		font-size: 1.02rem;
		letter-spacing: -0.015em;
		white-space: nowrap;
	}

	.brand__mark {
		display: grid;
		place-items: center;
		width: 30px;
		height: 30px;
		border-radius: 9px;
		background: var(--accent);
		color: #fff;
		box-shadow:
			inset 0 1px 0 rgb(255 255 255 / 0.28),
			inset 0 -1px 0 rgb(0 0 0 / 0.25);
	}

	.nav__links {
		display: flex;
		align-items: center;
		gap: 0.5rem;
		margin-left: auto;
	}

	.nav__version {
		display: inline-flex;
		align-items: center;
		color: rgb(255 255 255 / 0.62);
		font-size: 0.72rem;
		letter-spacing: 0.04em;
		padding: 0.25rem 0.35rem;
		border-radius: 999px;
	}

	.nav__version:hover {
		color: #fff;
	}

	.buy {
		display: inline-flex;
		align-items: center;
		gap: 0.45rem;
		padding: 0.58rem 0.95rem;
		border-radius: 999px;
		border: 1px solid rgb(0 0 0 / 0.5);
		background: var(--accent-button);
		color: var(--on-accent);
		font-family: var(--font-display);
		font-weight: 700;
		font-size: 0.9rem;
		line-height: 1;
		white-space: nowrap;
		box-shadow:
			inset 0 1px 0 rgb(255 255 255 / 0.22),
			0 2px 0 rgb(0 0 0 / 0.35);
		transition:
			background-color var(--dur-fast) var(--ease-out),
			transform var(--dur-fast) var(--ease-out);
	}

	.buy:hover {
		background: var(--tomato-deep);
		transform: translateY(-1px);
	}

	.buy:active {
		transform: translateY(1px);
	}

	/* Progress as a hairline inside the capsule, so it belongs to the notch
	   rather than to the page. */
	.nav__progress {
		position: absolute;
		left: 0.9rem;
		right: 0.9rem;
		bottom: 3px;
		height: 2px;
		border-radius: 2px;
		transform-origin: 0 50%;
		background: var(--accent);
		opacity: 0.8;
	}

	@media (max-width: 560px) {
		.nav__pill {
			/* Leave a visible step between rest and open on a phone: a
			   content-wide notch that grows to the full width. */
			width: min(88%, 340px);
			height: 40px;
			border-radius: 0 0 15px 15px;
			padding-left: 0.6rem;
		}

		.nav.scrolled .nav__pill {
			padding-left: 0.7rem;
		}

		.brand {
			font-size: 0.95rem;
			gap: 0.5rem;
		}

		.brand__mark {
			width: 27px;
			height: 27px;
		}

		.buy {
			padding: 0.55rem 0.8rem;
			font-size: 0.84rem;
		}

		.nav__version {
			display: none;
		}
	}

	/* Under 380px the capsule narrows to the screen: the wordmark and the
	   download button share one line, so the side padding and the gaps go
	   first. */
	@media (max-width: 380px) {
		.nav__pill {
			width: 96%;
			gap: 0.4rem;
			padding-right: 0.3rem;
		}

		.brand {
			font-size: 0.88rem;
			gap: 0.4rem;
		}

		.buy {
			padding: 0.55rem 0.62rem;
			font-size: 0.8rem;
		}
	}

	@media (prefers-reduced-motion: reduce) {
		.nav__pill {
			transition: background-color 200ms, box-shadow 200ms;
		}
	}
</style>
