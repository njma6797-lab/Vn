package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.FeedPost
import com.example.data.PublicProfile
import com.example.data.VnDirectoryData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Generates rich 1200x630 Facebook/Instagram ad-style PNG share cards with the user's
 * real photo/banner, radiant role badge, headline, and integrated vndigital.duckdns.org link.
 * Shares via FileProvider so WhatsApp/Instagram/X display the full image card instead of a bare URL.
 */
object VnShareCardGenerator {
    private const val WIDTH = 1200
    private const val HEIGHT = 630

    private fun roleMeta(level: String, isArabic: Boolean): Triple<String, Int, Int> = when (level) {
        "vn_owner" -> Triple(
            if (isArabic) "★ المالك الرسمي" else "★ VN OWNER",
            Color.parseColor("#FF321F"),
            Color.parseColor("#F59E0B")
        )
        "vn_admin" -> Triple(
            if (isArabic) "◆ مشرف معتمد" else "◆ MODERATOR",
            Color.parseColor("#94A3B8"),
            Color.parseColor("#E2E8F0")
        )
        "vn_team" -> Triple(
            if (isArabic) "● فريق VN / عامل" else "● VN WORKER",
            Color.parseColor("#FF321F"),
            Color.parseColor("#FB7185")
        )
        "professional" -> Triple(
            if (isArabic) "✓ محترف موثق" else "✓ PRO VERIFIED",
            Color.parseColor("#EAB308"),
            Color.parseColor("#FDE047")
        )
        "identity" -> Triple(
            if (isArabic) "✓ هوية موثقة" else "✓ VERIFIED",
            Color.parseColor("#3B82F6"),
            Color.parseColor("#93C5FD")
        )
        else -> Triple(
            if (isArabic) "مستخدم" else "USER",
            Color.parseColor("#52525B"),
            Color.parseColor("#A1A1AA")
        )
    }

    suspend fun shareProfileCard(
        context: Context,
        profile: PublicProfile,
        isArabic: Boolean
    ): Result<Unit> = runCatching {
        val file = withContext(Dispatchers.Default) {
            val bmp = generateProfileCard(context, profile, isArabic)
            saveCardToCache(context, bmp, "profile_${profile.username.ifBlank { profile.userId.take(6) }}.png")
        }
        val shareText = if (isArabic) {
            "${profile.fullName} — ${profile.specialization}\n${profile.headline.ifBlank { "عضو في شبكة VN DIGITAL الإبداعية" }}\n${VnDirectoryData.OFFICIAL_DOMAIN}"
        } else {
            "${profile.fullName} — ${profile.specialization}\n${profile.headline.ifBlank { "Creative professional on VN DIGITAL" }}\n${VnDirectoryData.OFFICIAL_DOMAIN}"
        }
        launchImageShare(context, file, shareText)
    }

    suspend fun sharePostCard(
        context: Context,
        post: FeedPost,
        authorAvatarDataUrl: String,
        authorBannerDataUrl: String,
        isArabic: Boolean
    ): Result<Unit> = runCatching {
        val file = withContext(Dispatchers.Default) {
            val bmp = generatePostCard(context, post, authorAvatarDataUrl, authorBannerDataUrl, isArabic)
            saveCardToCache(context, bmp, "post_${post.id.take(10)}.png")
        }
        val shareText = "${post.title}\n${post.body.take(180)}\n— ${post.authorName} • ${VnDirectoryData.OFFICIAL_DOMAIN}"
        launchImageShare(context, file, shareText)
    }

    private fun saveCardToCache(context: Context, bmp: Bitmap, filename: String): File {
        val dir = File(context.cacheDir, "share_cards").apply { mkdirs() }
        val file = File(dir, filename.replace(Regex("[^a-zA-Z0-9._-]"), "_"))
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        if (!bmp.isRecycled) bmp.recycle()
        return file
    }

    private fun launchImageShare(context: Context, file: File, text: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, "VN DIGITAL Share Card").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun generateProfileCard(
        context: Context,
        profile: PublicProfile,
        isArabic: Boolean
    ): Bitmap {
        val bmp = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawAdBackground(canvas, VnImageUtils.decodeDataUrlBitmap(profile.bannerDataUrl), null, context)
        drawBrandHeader(canvas, if (isArabic) "ملف مبدع معتمد" else "CREATIVE PROFILE")

        val (_, badgeStart, badgeEnd) = roleMeta(profile.verificationLevel, isArabic)
        val avatarBmp = VnImageUtils.decodeDataUrlBitmap(profile.avatarDataUrl)
        drawCircularAvatar(
            canvas = canvas,
            bmp = avatarBmp,
            name = profile.fullName,
            cx = 160f,
            cy = 278f,
            radius = 96f,
            ringStart = badgeStart,
            ringEnd = badgeEnd
        )

        val textX = 292f
        val (badgeLabel, _, _) = roleMeta(profile.verificationLevel, isArabic)
        drawBadgePill(canvas, badgeLabel, textX, 178f, badgeStart, badgeEnd)

        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(ellipsizeText(profile.fullName, namePaint, 820f), textX, 276f, namePaint)

        val rolePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FF4D3B")
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val sub = listOf(profile.specialization, profile.country).filter { it.isNotBlank() }.joinToString("  •  ")
        canvas.drawText(ellipsizeText(sub, rolePaint, 820f), textX, 322f, rolePaint)

        val summary = profile.cvSummary.ifBlank { profile.headline.ifBlank { profile.bio } }
            .ifBlank { if (isArabic) "عضو في شبكة VN DIGITAL العالمية للمبدعين" else "Creative professional on the global VN DIGITAL network." }
        drawMultilineText(
            canvas = canvas,
            text = summary,
            x = textX,
            y = 352f,
            maxWidth = 820,
            maxLines = 3,
            color = Color.parseColor("#E4E4E7"),
            textSize = 25f
        )

        // Skills strip
        var chipX = textX
        val chipPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        profile.skills.take(4).forEach { skill ->
            val w = chipPaint.measureText(skill) + 34f
            if (chipX + w < WIDTH - 64f) {
                val rect = RectF(chipX, 468f, chipX + w, 508f)
                canvas.drawRoundRect(rect, 20f, 20f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(46, 255, 255, 255)
                })
                canvas.drawRoundRect(rect, 20f, 20f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(72, 255, 255, 255)
                    style = Paint.Style.STROKE
                    strokeWidth = 1.5f
                })
                canvas.drawText(skill, chipX + 17f, 495f, chipPaint)
                chipX += w + 12f
            }
        }

        drawFooterBar(
            canvas = canvas,
            domainText = "vndigital.duckdns.org/u/${profile.username.ifBlank { "member" }}",
            ctaText = if (isArabic) "عرض الملف" else "VIEW PROFILE"
        )
        avatarBmp?.recycle()
        return bmp
    }

    private fun generatePostCard(
        context: Context,
        post: FeedPost,
        authorAvatarDataUrl: String,
        authorBannerDataUrl: String,
        isArabic: Boolean
    ): Bitmap {
        val bmp = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val fallbackRes = when (post.imageKey) {
            "branding" -> R.drawable.img_portfolio_branding
            "campaign" -> R.drawable.img_portfolio_campaign
            "digital" -> R.drawable.img_portfolio_digital
            else -> R.drawable.img_vn_social_cover
        }
        val bannerBmp = VnImageUtils.decodeDataUrlBitmap(authorBannerDataUrl)
        drawAdBackground(canvas, bannerBmp, fallbackRes, context)
        drawBrandHeader(canvas, post.postType.replace('_', ' ').uppercase())

        val (badgeLabel, badgeStart, badgeEnd) = roleMeta(post.authorVerification, isArabic)
        val avatarBmp = VnImageUtils.decodeDataUrlBitmap(authorAvatarDataUrl)
        drawCircularAvatar(canvas, avatarBmp, post.authorName, 108f, 198f, 46f, badgeStart, badgeEnd)

        val authorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(post.authorName, 174f, 194f, authorPaint)
        drawBadgePill(canvas, badgeLabel, 174f, 206f, badgeStart, badgeEnd, compact = true)

        drawMultilineText(
            canvas = canvas,
            text = post.title,
            x = 64f,
            y = 282f,
            maxWidth = WIDTH - 128,
            maxLines = 2,
            color = Color.WHITE,
            textSize = 50f,
            bold = true
        )
        drawMultilineText(
            canvas = canvas,
            text = post.body,
            x = 64f,
            y = 414f,
            maxWidth = WIDTH - 128,
            maxLines = 3,
            color = Color.parseColor("#E4E4E7"),
            textSize = 26f
        )

        drawFooterBar(
            canvas = canvas,
            domainText = "vndigital.duckdns.org  •  ${post.category}",
            ctaText = if (isArabic) "اقرأ المزيد" else "OPEN IN VN"
        )
        avatarBmp?.recycle()
        return bmp
    }

    private fun drawAdBackground(canvas: Canvas, customBanner: Bitmap?, fallbackRes: Int?, context: Context) {
        canvas.drawColor(Color.parseColor("#0B0B0D"))
        val bg = customBanner ?: fallbackRes?.let { runCatching { BitmapFactory.decodeResource(context.resources, it) }.getOrNull() }
        if (bg != null) {
            val srcRatio = bg.width.toFloat() / bg.height.toFloat()
            val dstRatio = WIDTH.toFloat() / HEIGHT.toFloat()
            val srcRect = if (srcRatio > dstRatio) {
                val cw = (bg.height * dstRatio).toInt()
                val l = (bg.width - cw) / 2
                Rect(l, 0, l + cw, bg.height)
            } else {
                val ch = (bg.width / dstRatio).toInt()
                val t = (bg.height - ch) / 2
                Rect(0, t, bg.width, t + ch)
            }
            val p = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG).apply { alpha = 155 }
            canvas.drawBitmap(bg, srcRect, Rect(0, 0, WIDTH, HEIGHT), p)
            if (!bg.isRecycled) bg.recycle()
        }

        // Studio dark vignette + crimson ambient glow
        canvas.drawRect(
            0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(),
            Paint().apply {
                shader = LinearGradient(
                    0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(),
                    intArrayOf(
                        Color.argb(235, 11, 11, 13),
                        Color.argb(185, 15, 12, 14),
                        Color.argb(242, 11, 11, 13)
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
        )
        canvas.drawCircle(
            WIDTH * 0.85f, HEIGHT * 0.22f, 440f,
            Paint().apply {
                shader = RadialGradient(
                    WIDTH * 0.85f, HEIGHT * 0.22f, 440f,
                    Color.argb(95, 255, 50, 31),
                    Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
            }
        )
        // Outer framing border
        canvas.drawRoundRect(
            RectF(22f, 22f, WIDTH - 22f, HEIGHT - 22f),
            30f, 30f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(80, 255, 50, 31)
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
            }
        )
    }

    private fun drawBrandHeader(canvas: Canvas, tag: String) {
        val logoBox = RectF(64f, 54f, 116f, 106f)
        canvas.drawRoundRect(logoBox, 12f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FF321F")
        })
        val vnPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 24f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("VN", 90f, 89f, vnPaint)

        val wordPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 28f
            letterSpacing = 0.08f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("VN DIGITAL", 132f, 89f, wordPaint)

        val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FF4D3B")
            textSize = 18f
            letterSpacing = 0.12f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val tw = tagPaint.measureText(tag) + 34f
        val pill = RectF(WIDTH - 64f - tw, 58f, WIDTH - 64f, 98f)
        canvas.drawRoundRect(pill, 20f, 20f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(55, 255, 50, 31)
        })
        canvas.drawText(tag, WIDTH - 81f, 84f, tagPaint)
    }

    private fun drawBadgePill(
        canvas: Canvas,
        label: String,
        x: Float,
        y: Float,
        startColor: Int,
        endColor: Int,
        compact: Boolean = false
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = if (compact) 16f else 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val h = if (compact) 30f else 38f
        val padH = if (compact) 16f else 22f
        val w = paint.measureText(label) + padH * 2f
        val rect = RectF(x, y, x + w, y + h)
        canvas.drawRoundRect(rect, h / 2f, h / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(x, y, x + w, y + h, startColor, endColor, Shader.TileMode.CLAMP)
        })
        canvas.drawText(label, x + padH, y + h * 0.68f, paint)
    }

    private fun drawCircularAvatar(
        canvas: Canvas,
        bmp: Bitmap?,
        name: String,
        cx: Float,
        cy: Float,
        radius: Float,
        ringStart: Int,
        ringEnd: Int
    ) {
        // Outer luminous ring
        canvas.drawCircle(cx, cy, radius + 7f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(cx - radius, cy - radius, cx + radius, cy + radius, ringStart, ringEnd, Shader.TileMode.CLAMP)
        })
        canvas.drawCircle(cx, cy, radius + 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B0B0D")
        })
        if (bmp != null) {
            val scaled = Bitmap.createScaledBitmap(bmp, (radius * 2).toInt(), (radius * 2).toInt(), true)
            val shader = BitmapShader(scaled, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.shader = shader }
            canvas.save()
            canvas.translate(cx - radius, cy - radius)
            canvas.drawCircle(radius, radius, radius, paint)
            canvas.restore()
            if (scaled !== bmp && !scaled.isRecycled) scaled.recycle()
        } else {
            canvas.drawCircle(cx, cy, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1D1D22")
            })
            val initials = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.take(2)
                .joinToString("") { it.first().uppercaseChar().toString() }.ifBlank { "VN" }
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = radius * 0.66f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val fm = tp.fontMetrics
            canvas.drawText(initials, cx, cy - (fm.ascent + fm.descent) / 2f, tp)
        }
    }

    private fun drawFooterBar(canvas: Canvas, domainText: String, ctaText: String) {
        val bar = RectF(64f, HEIGHT - 102f, WIDTH - 64f, HEIGHT - 42f)
        canvas.drawRoundRect(bar, 30f, 30f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(215, 21, 21, 24)
        })
        canvas.drawRoundRect(bar, 30f, 30f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(95, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
        })
        val domPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E4E4E7")
            textSize = 22f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText(ellipsizeText(domainText, domPaint, 760f), 96f, HEIGHT - 64f, domPaint)

        val ctaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 19f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val ctaW = ctaPaint.measureText(ctaText) + 46f
        val ctaRect = RectF(WIDTH - 76f - ctaW, HEIGHT - 92f, WIDTH - 76f, HEIGHT - 52f)
        canvas.drawRoundRect(ctaRect, 20f, 20f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(ctaRect.left, ctaRect.top, ctaRect.right, ctaRect.bottom,
                Color.parseColor("#FF321F"), Color.parseColor("#B81D10"), Shader.TileMode.CLAMP)
        })
        canvas.drawText(ctaText, ctaRect.centerX(), HEIGHT - 65f, ctaPaint)
    }

    private fun drawMultilineText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Int,
        maxLines: Int,
        color: Int,
        textSize: Float,
        bold: Boolean = false
    ) {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.textSize = textSize
            this.typeface = if (bold) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.DEFAULT
        }
        val layout = StaticLayout.Builder.obtain(text.trim(), 0, text.trim().length, paint, maxWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setMaxLines(maxLines)
            .setLineSpacing(6f, 1f)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun ellipsizeText(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var trimmed = text
        while (trimmed.length > 1 && paint.measureText("$trimmed…") > maxWidth) {
            trimmed = trimmed.dropLast(1)
        }
        return "$trimmed…"
    }
}
