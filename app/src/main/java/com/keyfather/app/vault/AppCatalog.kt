package com.keyfather.app.vault

import androidx.annotation.DrawableRes
import com.keyfather.app.R

/** An app that Keyfather ships an icon for. */
data class CatalogApp(
    val id: String,
    val label: String,
    @param:DrawableRes val icon: Int,
)

/**
 * The apps offered in the picker, sorted by name. The list is built in, so it needs no network
 * and no access to what is installed. Logos are the trademarks of their owners.
 */
object AppCatalog {
    val apps: List<CatalogApp> =
        listOf(
            CatalogApp("airbnb", "Airbnb", R.drawable.app_airbnb),
            CatalogApp("airtel", "Airtel", R.drawable.app_airtel),
            CatalogApp("amazon", "Amazon", R.drawable.app_amazon),
            CatalogApp("apple", "Apple", R.drawable.app_apple),
            CatalogApp("asana", "Asana", R.drawable.app_asana),
            CatalogApp("atlassian", "Atlassian", R.drawable.app_atlassian),
            CatalogApp("battledotnet", "Battle.net", R.drawable.app_battledotnet),
            CatalogApp("behance", "Behance", R.drawable.app_behance),
            CatalogApp("binance", "Binance", R.drawable.app_binance),
            CatalogApp("bitbucket", "Bitbucket", R.drawable.app_bitbucket),
            CatalogApp("bluesky", "Bluesky", R.drawable.app_bluesky),
            CatalogApp("bookingdotcom", "Booking.com", R.drawable.app_bookingdotcom),
            CatalogApp("openai", "ChatGPT", R.drawable.app_openai),
            CatalogApp("claude", "Claude", R.drawable.app_claude),
            CatalogApp("cloudflare", "Cloudflare", R.drawable.app_cloudflare),
            CatalogApp("coinbase", "Coinbase", R.drawable.app_coinbase),
            CatalogApp("coursera", "Coursera", R.drawable.app_coursera),
            CatalogApp("crunchyroll", "Crunchyroll", R.drawable.app_crunchyroll),
            CatalogApp("deezer", "Deezer", R.drawable.app_deezer),
            CatalogApp("digitalocean", "DigitalOcean", R.drawable.app_digitalocean),
            CatalogApp("discord", "Discord", R.drawable.app_discord),
            CatalogApp("docker", "Docker", R.drawable.app_docker),
            CatalogApp("dribbble", "Dribbble", R.drawable.app_dribbble),
            CatalogApp("dropbox", "Dropbox", R.drawable.app_dropbox),
            CatalogApp("duolingo", "Duolingo", R.drawable.app_duolingo),
            CatalogApp("ebay", "eBay", R.drawable.app_ebay),
            CatalogApp("ea", "Electronic Arts", R.drawable.app_ea),
            CatalogApp("epicgames", "Epic Games", R.drawable.app_epicgames),
            CatalogApp("etsy", "Etsy", R.drawable.app_etsy),
            CatalogApp("evernote", "Evernote", R.drawable.app_evernote),
            CatalogApp("expedia", "Expedia", R.drawable.app_expedia),
            CatalogApp("facebook", "Facebook", R.drawable.app_facebook),
            CatalogApp("figma", "Figma", R.drawable.app_figma),
            CatalogApp("fitbit", "Fitbit", R.drawable.app_fitbit),
            CatalogApp("github", "GitHub", R.drawable.app_github),
            CatalogApp("gitlab", "GitLab", R.drawable.app_gitlab),
            CatalogApp("gmail", "Gmail", R.drawable.app_gmail),
            CatalogApp("google", "Google", R.drawable.app_google),
            CatalogApp("googledrive", "Google Drive", R.drawable.app_googledrive),
            CatalogApp("googlepay", "Google Pay", R.drawable.app_googlepay),
            CatalogApp("ikea", "IKEA", R.drawable.app_ikea),
            CatalogApp("instagram", "Instagram", R.drawable.app_instagram),
            CatalogApp("kick", "Kick", R.drawable.app_kick),
            CatalogApp("kindle", "Kindle", R.drawable.app_amazon),
            CatalogApp("linkedin", "LinkedIn", R.drawable.app_linkedinin),
            CatalogApp("mastodon", "Mastodon", R.drawable.app_mastodon),
            CatalogApp("medium", "Medium", R.drawable.app_medium),
            CatalogApp("messenger", "Messenger", R.drawable.app_messenger),
            CatalogApp("microsoft", "Microsoft", R.drawable.app_microsoft),
            CatalogApp("netflix", "Netflix", R.drawable.app_netflix),
            CatalogApp("notion", "Notion", R.drawable.app_notion),
            CatalogApp("nvidia", "NVIDIA", R.drawable.app_nvidia),
            CatalogApp("paypal", "PayPal", R.drawable.app_paypal),
            CatalogApp("paytm", "Paytm", R.drawable.app_paytm),
            CatalogApp("phonepe", "PhonePe", R.drawable.app_phonepe),
            CatalogApp("pinterest", "Pinterest", R.drawable.app_pinterest),
            CatalogApp("playstation", "PlayStation", R.drawable.app_playstation),
            CatalogApp("proton", "Proton", R.drawable.app_proton),
            CatalogApp("quora", "Quora", R.drawable.app_quora),
            CatalogApp("reddit", "Reddit", R.drawable.app_reddit),
            CatalogApp("revolut", "Revolut", R.drawable.app_revolut),
            CatalogApp("riotgames", "Riot Games", R.drawable.app_riotgames),
            CatalogApp("roblox", "Roblox", R.drawable.app_roblox),
            CatalogApp("samsung", "Samsung", R.drawable.app_samsung),
            CatalogApp("shopify", "Shopify", R.drawable.app_shopify),
            CatalogApp("signal", "Signal", R.drawable.app_signal),
            CatalogApp("slack", "Slack", R.drawable.app_slack),
            CatalogApp("snapchat", "Snapchat", R.drawable.app_snapchat),
            CatalogApp("spotify", "Spotify", R.drawable.app_spotify),
            CatalogApp("stackoverflow", "Stack Overflow", R.drawable.app_stackoverflow),
            CatalogApp("steam", "Steam", R.drawable.app_steam),
            CatalogApp("strava", "Strava", R.drawable.app_strava),
            CatalogApp("stripe", "Stripe", R.drawable.app_stripe),
            CatalogApp("swiggy", "Swiggy", R.drawable.app_swiggy),
            CatalogApp("telegram", "Telegram", R.drawable.app_telegram),
            CatalogApp("threads", "Threads", R.drawable.app_threads),
            CatalogApp("tiktok", "TikTok", R.drawable.app_tiktok),
            CatalogApp("tinder", "Tinder", R.drawable.app_tinder),
            CatalogApp("trello", "Trello", R.drawable.app_trello),
            CatalogApp("tumblr", "Tumblr", R.drawable.app_tumblr),
            CatalogApp("twitch", "Twitch", R.drawable.app_twitch),
            CatalogApp("uber", "Uber", R.drawable.app_uber),
            CatalogApp("udemy", "Udemy", R.drawable.app_udemy),
            CatalogApp("vimeo", "Vimeo", R.drawable.app_vimeo),
            CatalogApp("whatsapp", "WhatsApp", R.drawable.app_whatsapp),
            CatalogApp("wikipedia", "Wikipedia", R.drawable.app_wikipedia),
            CatalogApp("wise", "Wise", R.drawable.app_wise),
            CatalogApp("wordpress", "WordPress", R.drawable.app_wordpress),
            CatalogApp("x", "X", R.drawable.app_x),
            CatalogApp("xbox", "Xbox", R.drawable.app_xbox),
            CatalogApp("yahoo", "Yahoo", R.drawable.app_yahoo),
            CatalogApp("youtube", "YouTube", R.drawable.app_youtube),
            CatalogApp("zomato", "Zomato", R.drawable.app_zomato),
            CatalogApp("zoom", "Zoom", R.drawable.app_zoom),
        )

    private val byId = apps.associateBy { it.id }

    fun find(id: String?): CatalogApp? = byId[id]

    /** Shown before anything is typed, most used first. */
    val popular: List<CatalogApp> =
        listOf(
            "google",
            "whatsapp",
            "instagram",
            "facebook",
            "youtube",
            "gmail",
            "amazon",
            "netflix",
            "x",
            "microsoft",
            "apple",
            "linkedin",
            "spotify",
            "snapchat",
        ).map(byId::getValue)

    /** Every app whose name contains [query], or the [popular] ones if nothing is typed. */
    fun search(query: String): List<CatalogApp> {
        val wanted = query.trim()
        if (wanted.isEmpty()) return popular
        return apps.filter { it.label.contains(wanted, ignoreCase = true) }
    }
}
