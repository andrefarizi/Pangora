package com.pangora.app.core.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pangora.app.R

object PangoraIcons {
    val AlarmClock = R.drawable.ic_lucide_alarm_clock
    val ArrowLeft = R.drawable.ic_lucide_arrow_left
    val ArrowRight = R.drawable.ic_lucide_arrow_right
    val ArrowUpDown = R.drawable.ic_lucide_arrow_up_down
    val BadgeCheck = R.drawable.ic_lucide_badge_check
    val BatteryFull = R.drawable.ic_lucide_battery_full
    val Bell = R.drawable.ic_lucide_bell
    val Bike = R.drawable.ic_lucide_bike
    val BookOpen = R.drawable.ic_lucide_book_open
    val Bookmark = R.drawable.ic_lucide_bookmark
    val CalendarDays = R.drawable.ic_lucide_calendar_days
    val CalendarPlus = R.drawable.ic_lucide_calendar_plus
    val Camera = R.drawable.ic_lucide_camera
    val ChartColumn = R.drawable.ic_lucide_chart_column
    val Check = R.drawable.ic_lucide_check
    val ChefHat = R.drawable.ic_lucide_chef_hat
    val ChevronDown = R.drawable.ic_lucide_chevron_down
    val ChevronRight = R.drawable.ic_lucide_chevron_right
    val CircleAlert = R.drawable.ic_lucide_circle_alert
    val CircleCheck = R.drawable.ic_lucide_circle_check
    val CircleHelp = R.drawable.ic_lucide_circle_help
    val CirclePlay = R.drawable.ic_lucide_circle_play
    val CircleX = R.drawable.ic_lucide_circle_x
    val ClipboardList = R.drawable.ic_lucide_clipboard_list
    val Clock = R.drawable.ic_lucide_clock
    val CookingPot = R.drawable.ic_lucide_cooking_pot
    val CornerUpLeft = R.drawable.ic_lucide_corner_up_left
    val CornerUpRight = R.drawable.ic_lucide_corner_up_right
    val Ellipsis = R.drawable.ic_lucide_ellipsis
    val ExternalLink = R.drawable.ic_lucide_external_link
    val Eye = R.drawable.ic_lucide_eye
    val EyeOff = R.drawable.ic_lucide_eye_off
    val Filter = R.drawable.ic_lucide_filter
    val Flame = R.drawable.ic_lucide_flame
    val FolderPlus = R.drawable.ic_lucide_folder_plus
    val Footprints = R.drawable.ic_lucide_footprints
    val GripVertical = R.drawable.ic_lucide_grip_vertical
    val Hand = R.drawable.ic_lucide_hand
    val Headset = R.drawable.ic_lucide_headset
    val Heart = R.drawable.ic_lucide_heart
    val History = R.drawable.ic_lucide_history
    val House = R.drawable.ic_lucide_house
    val Image = R.drawable.ic_lucide_image
    val ImagePlus = R.drawable.ic_lucide_image_plus
    val Info = R.drawable.ic_lucide_info
    val Layers = R.drawable.ic_lucide_layers
    val Leaf = R.drawable.ic_lucide_leaf
    val Lightbulb = R.drawable.ic_lucide_lightbulb
    val ListChecks = R.drawable.ic_lucide_list_checks
    val LocateFixed = R.drawable.ic_lucide_locate_fixed
    val Lock = R.drawable.ic_lucide_lock
    val LogOut = R.drawable.ic_lucide_log_out
    val Mail = R.drawable.ic_lucide_mail
    val Map = R.drawable.ic_lucide_map
    val MapPin = R.drawable.ic_lucide_map_pin
    val MessageCircle = R.drawable.ic_lucide_message_circle
    val Mic = R.drawable.ic_lucide_mic
    val Minus = R.drawable.ic_lucide_minus
    val Navigation = R.drawable.ic_lucide_navigation
    val Pause = R.drawable.ic_lucide_pause
    val Pencil = R.drawable.ic_lucide_pencil
    val Phone = R.drawable.ic_lucide_phone
    val PiggyBank = R.drawable.ic_lucide_piggy_bank
    val Play = R.drawable.ic_lucide_play
    val Plus = R.drawable.ic_lucide_plus
    val Receipt = R.drawable.ic_lucide_receipt
    val RefreshCw = R.drawable.ic_lucide_refresh_cw
    val Reply = R.drawable.ic_lucide_reply
    val RotateCcw = R.drawable.ic_lucide_rotate_ccw
    val ScanLine = R.drawable.ic_lucide_scan_line
    val Search = R.drawable.ic_lucide_search
    val SearchX = R.drawable.ic_lucide_search_x
    val Send = R.drawable.ic_lucide_send
    val Settings = R.drawable.ic_lucide_settings
    val Share2 = R.drawable.ic_lucide_share_2
    val ShoppingBasket = R.drawable.ic_lucide_shopping_basket
    val Signal = R.drawable.ic_lucide_signal
    val SkipBack = R.drawable.ic_lucide_skip_back
    val SkipForward = R.drawable.ic_lucide_skip_forward
    val SlidersHorizontal = R.drawable.ic_lucide_sliders_horizontal
    val Sparkles = R.drawable.ic_lucide_sparkles
    val SquarePen = R.drawable.ic_lucide_square_pen
    val Star = R.drawable.ic_lucide_star
    val Store = R.drawable.ic_lucide_store
    val Sun = R.drawable.ic_lucide_sun
    val SunDim = R.drawable.ic_lucide_sun_dim
    val Target = R.drawable.ic_lucide_target
    val ThumbsUp = R.drawable.ic_lucide_thumbs_up
    val TicketPercent = R.drawable.ic_lucide_ticket_percent
    val Timer = R.drawable.ic_lucide_timer
    val Trash2 = R.drawable.ic_lucide_trash_2
    val TrendingDown = R.drawable.ic_lucide_trending_down
    val Trophy = R.drawable.ic_lucide_trophy
    val Upload = R.drawable.ic_lucide_upload
    val UserPlus = R.drawable.ic_lucide_user_plus
    val UserRound = R.drawable.ic_lucide_user_round
    val Users = R.drawable.ic_lucide_users
    val Utensils = R.drawable.ic_lucide_utensils
    val Volume2 = R.drawable.ic_lucide_volume_2
    val Wallet = R.drawable.ic_lucide_wallet
    val WandSparkles = R.drawable.ic_lucide_wand_sparkles
    val Wifi = R.drawable.ic_lucide_wifi
    val X = R.drawable.ic_lucide_x
    val Zap = R.drawable.ic_lucide_zap
}

@Composable
fun PangoraIcon(
    @DrawableRes iconRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier.size(20.dp),
    tint: Color = LocalContentColor.current
) {
    Icon(
        painter = painterResource(id = iconRes),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint
    )
}

@Composable
fun PangoraIcon(
    @DrawableRes icon: Int,
    contentDescription: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    Icon(
        painter = painterResource(id = icon),
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        tint = tint
    )
}
