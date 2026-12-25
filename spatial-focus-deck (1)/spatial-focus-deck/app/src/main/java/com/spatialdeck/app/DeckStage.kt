package com.spatialdeck.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.component.TransformComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.foundation.content.AttachmentPanel
import com.pico.spatial.ui.foundation.content.SpatialView

import kotlinx.coroutines.CoroutineScope
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// ── Layout ─────────────────────────────────────────────────────────────────
private const val PANEL_Y = 1.45f
private const val PANEL_Z = -1.55f
private const val TIMER_X = -1.0f
private const val CODE_X = 0.0f
private const val REPLY_X = 1.0f
private const val RING_RADIUS = 0.17f

// ── Palette ────────────────────────────────────────────────────────────────
private val TextColor = Color(0xFFEEF3FF)
private val MutedColor = Color(0xFF8E9BBF)
private val AccentColor = Color(0xFF7CC4FF)
private val MintColor = Color(0xFF7EF0B4)
private val WarnColor = Color(0xFFFFC978)
private val ErrorColor = Color(0xFFFF8F9B)
private val GlassColor = Color(0xE60D1327)
private val StrokeColor = Color(0x557CC4FF)
private val FieldColor = Color(0x99030610)

@Composable
fun DeckStage() {
    val controller = remember { DeckController() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(controller) {
        controller.runClock()
    }

    SpatialView(
        modifier = Modifier.fillMaxSize(),

        initial = { content, attachments ->
            // ── Dark space room ────────────────────────────────────────────
            val wallMaterial = UnlitMaterial.create(BlendingMode.OPAQUE).apply {
                setBaseColor(Color4(0.012f, 0.016f, 0.035f, 1f))
            }
            val wallMeshBack = MeshResource.createBox(size = Vector3(24f, 12f, 0.05f))
            val wallMeshSide = MeshResource.createBox(size = Vector3(0.05f, 12f, 24f))
            val floorMesh = MeshResource.createBox(size = Vector3(24f, 0.05f, 24f))

            val backWall = ModelEntity(wallMeshBack, wallMaterial)
            backWall.components[TransformComponent::class.java]
                ?.setPosition(Vector3(0f, 2.5f, -7f))
            content.addEntity(backWall)

            val leftWall = ModelEntity(wallMeshSide, wallMaterial)
            leftWall.components[TransformComponent::class.java]
                ?.setPosition(Vector3(-8f, 2.5f, -3f))
            content.addEntity(leftWall)

            val rightWall = ModelEntity(wallMeshSide, wallMaterial)
            rightWall.components[TransformComponent::class.java]
                ?.setPosition(Vector3(8f, 2.5f, -3f))
            content.addEntity(rightWall)

            val floor = ModelEntity(floorMesh, wallMaterial)
            floor.components[TransformComponent::class.java]
                ?.setPosition(Vector3(0f, -0.03f, -3f))
            content.addEntity(floor)

            // ── Floating star particles ───────────────────────────────────
            val starMeshes = listOf(
                MeshResource.createSphere(0.008f),
                MeshResource.createSphere(0.014f),
                MeshResource.createSphere(0.022f),
            )
            val starMaterials = listOf(
                UnlitMaterial.create(BlendingMode.OPAQUE).apply {
                    setBaseColor(Color4(0.62f, 0.72f, 0.95f, 1f))
                },
                UnlitMaterial.create(BlendingMode.OPAQUE).apply {
                    setBaseColor(Color4(0.78f, 0.86f, 1f, 1f))
                },
                UnlitMaterial.create(BlendingMode.OPAQUE).apply {
                    setBaseColor(Color4(0.48f, 0.74f, 1f, 1f))
                },
            )

            repeat(180) { index ->
                val star = ModelEntity(
                    starMeshes[index % starMeshes.size],
                    starMaterials[index % starMaterials.size],
                )
                val x = (Random.nextFloat() * 2f - 1f) * 7f
                val y = 0.3f + Random.nextFloat() * 6f
                val z = -6.5f + Random.nextFloat() * 7.5f
                star.components[TransformComponent::class.java]
                    ?.setPosition(Vector3(x, y, z))
                content.addEntity(star)
            }

            // ── 3D Pomodoro ring ───────────────────────────────────────────
            val ring = ModelEntity(
                MeshResource.createTorus(RING_RADIUS, 0.006f),
                UnlitMaterial.create(BlendingMode.OPAQUE).apply {
                    setBaseColor(Color4(0.20f, 0.28f, 0.50f, 1f))
                },
            )
            ring.components[TransformComponent::class.java]?.apply {
                setPosition(Vector3(TIMER_X, PANEL_Y, PANEL_Z + 0.03f))
                setEulerAngles(EulerAngles(90f, 0f, 0f))
            }
            content.addEntity(ring)

            val hand = ModelEntity(
                MeshResource.createSphere(0.018f),
                UnlitMaterial.create(BlendingMode.OPAQUE).apply {
                    setBaseColor(Color4(0.49f, 0.77f, 1f, 1f))
                },
            )
            hand.setName("timer_hand")
            hand.components[TransformComponent::class.java]?.setPosition(
                Vector3(TIMER_X + RING_RADIUS, PANEL_Y, PANEL_Z + 0.05f),
            )
            content.addEntity(hand)

            // ── Spatial 2D panels, positioned in 3D ────────────────────────
            attachments.entity(id = "timer_panel")?.apply {
                components[TransformComponent::class.java]
                    ?.setPosition(Vector3(TIMER_X, PANEL_Y, PANEL_Z))
                content.addEntity(this)
            }
            attachments.entity(id = "code_panel")?.apply {
                components[TransformComponent::class.java]
                    ?.setPosition(Vector3(CODE_X, PANEL_Y, PANEL_Z))
                content.addEntity(this)
            }
            attachments.entity(id = "reply_panel")?.apply {
                components[TransformComponent::class.java]
                    ?.setPosition(Vector3(REPLY_X, PANEL_Y, PANEL_Z))
                content.addEntity(this)
            }
        },

        update = { content, _ ->
            // The timer hand orbits the ring as the block runs down.
            val hand = content.entities.find { it.getName() == "timer_hand" }
            val duration = controller.durationMs().coerceAtLeast(1L)
            val fraction = (controller.remainingMs.toFloat() / duration).coerceIn(0f, 1f)
            val angle = fraction * (2.0 * PI)
            hand?.components?.get(TransformComponent::class.java)?.setPosition(
                Vector3(
                    TIMER_X + (RING_RADIUS * cos(angle)).toFloat(),
                    PANEL_Y + (RING_RADIUS * sin(angle)).toFloat(),
                    PANEL_Z + 0.05f,
                ),
            )
        },

        attachments = {
            AttachmentPanel(id = "timer_panel") { TimerPanel(controller) }
            AttachmentPanel(id = "code_panel") { CodePanel(controller, scope) }
            AttachmentPanel(id = "reply_panel") { ReplyPanel(controller) }
        },
    )
}

// ── Shared UI ──────────────────────────────────────────────────────────────

@Composable
private fun Glass(width: Dp, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .width(width)
            .clip(RoundedCornerShape(28.dp))
            .background(GlassColor)
            .border(1.dp, StrokeColor, RoundedCornerShape(28.dp))
            .padding(22.dp),
        content = content,
    )
}

@Composable
private fun Pill(
    label: String,
    primary: Boolean = false,
    active: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val background = when {
        !enabled -> Color(0x33FFFFFF)
        primary -> AccentColor
        active -> Color(0x477CC4FF)
        else -> Color(0x14FFFFFF)
    }
    val foreground = if (primary) Color(0xFF061020) else TextColor

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .border(1.dp, if (active) AccentColor else Color(0x337CC4FF), RoundedCornerShape(50))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = foreground,
            fontWeight = if (primary) FontWeight.Bold else FontWeight.Medium,
            fontSize = 15.sp,
        )
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    mono: Boolean = false,
    password: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
) {
    Column(modifier = modifier) {
        Text(text = label, color = MutedColor, fontSize = 12.sp)
        Spacer(Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = onChange,
            singleLine = singleLine,
            minLines = minLines,
            textStyle = TextStyle(
                color = TextColor,
                fontSize = 13.sp,
                fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
            ),
            visualTransformation = if (password) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            cursorBrush = SolidColor(AccentColor),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(FieldColor)
                .border(1.dp, Color(0x337CC4FF), RoundedCornerShape(12.dp))
                .padding(12.dp),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(text = placeholder, color = MutedColor, fontSize = 13.sp)
                    }
                    inner()
                }
            },
        )
    }
}

// ── Timer panel ────────────────────────────────────────────────────────────

@Composable
private fun TimerPanel(controller: DeckController) {
    val focus = controller.mode == Mode.FOCUS

    Glass(width = 340.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "POMODORO",
                color = TextColor,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = if (focus) "FOCUS" else "BREAK",
                color = if (focus) AccentColor else MintColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill(
                label = "Focus 25",
                active = focus,
                onClick = { controller.setMode(Mode.FOCUS) },
            )
            Pill(
                label = "Break 5",
                active = !focus,
                onClick = { controller.setMode(Mode.BREAK) },
            )
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = clockText(controller.remainingMs),
            color = TextColor,
            fontSize = 64.sp,
            fontWeight = FontWeight.Light,
            fontFamily = FontFamily.Monospace,
        )

        Text(
            text = when {
                controller.running && focus -> "Focusing"
                controller.running && !focus -> "On break"
                controller.remainingMs < controller.durationMs() -> "Paused"
                else -> "Ready"
            },
            color = if (focus) AccentColor else MintColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Focus blocks completed: ${controller.completed}",
            color = MutedColor,
            fontSize = 13.sp,
        )

        Spacer(Modifier.height(18.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Pill(
                label = if (controller.running) "Pause" else "Start",
                primary = true,
                onClick = { controller.toggle() },
            )
            Pill(label = "Reset", onClick = { controller.reset() })
        }
    }
}

// ── Code panel ─────────────────────────────────────────────────────────────

@Composable
private fun CodePanel(controller: DeckController, scope: CoroutineScope) {
    Glass(width = 430.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "CODE DECK",
                color = TextColor,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
            )
            Spacer(Modifier.weight(1f))
            Text(text = "OpenAI-compatible", color = MutedColor, fontSize = 12.sp)
        }

        Spacer(Modifier.height(12.dp))

        Field(
            label = "API key",
            value = controller.apiKey,
            onChange = { controller.apiKey = it },
            placeholder = "sk-…",
            password = true,
        )

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Field(
                label = "Model",
                value = controller.model,
                onChange = { controller.model = it },
                modifier = Modifier.weight(1f),
            )
            Field(
                label = "Endpoint",
                value = controller.baseUrl,
                onChange = { controller.baseUrl = it },
                modifier = Modifier.weight(2f),
            )
        }

        Spacer(Modifier.height(10.dp))

        Field(
            label = "Code or text",
            value = controller.snippet,
            onChange = { controller.snippet = it },
            placeholder = "Paste code or text…",
            mono = true,
            singleLine = false,
            minLines = 6,
        )

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill(
                label = "Review",
                primary = true,
                enabled = controller.aiStatus != AiStatus.LOADING,
                onClick = { controller.runAi("review", scope) },
            )
            Pill(
                label = "Summarize",
                primary = true,
                enabled = controller.aiStatus != AiStatus.LOADING,
                onClick = { controller.runAi("summary", scope) },
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill(
                label = "Load sample",
                onClick = { controller.snippet = SAMPLE_SNIPPET },
            )
            Pill(
                label = "Clear",
                onClick = { controller.snippet = "" },
            )
            Pill(
                label = "Stop",
                enabled = controller.aiStatus == AiStatus.LOADING,
                onClick = { controller.stopAi() },
            )
        }

        if (controller.notice.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = controller.notice,
                color = WarnColor,
                fontSize = 12.sp,
            )
        }
    }
}

// ── Reply panel ────────────────────────────────────────────────────────────

@Composable
private fun ReplyPanel(controller: DeckController) {
    val clipboard = LocalClipboardManager.current

    Glass(width = 430.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (controller.aiKind == "summary") "AI SUMMARY" else "AI REVIEW",
                color = TextColor,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = when (controller.aiStatus) {
                    AiStatus.IDLE -> ""
                    AiStatus.LOADING -> "Thinking…"
                    AiStatus.DONE -> "Done"
                    AiStatus.ERROR -> "Error"
                },
                color = if (controller.aiStatus == AiStatus.ERROR) ErrorColor else AccentColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(Modifier.height(12.dp))

        when {
            controller.aiStatus == AiStatus.ERROR -> {
                Text(
                    text = controller.aiError,
                    color = ErrorColor,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            }

            controller.aiText.isNotBlank() -> {
                Column(
                    modifier = Modifier
                        .height(430.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = controller.aiText,
                        color = TextColor,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                    )
                }
            }

            controller.aiStatus == AiStatus.LOADING -> {
                Text(
                    text = "Waiting for the model…",
                    color = MutedColor,
                    fontSize = 14.sp,
                )
            }

            else -> {
                Text(
                    text = "Add code or text on the Code Deck, then choose Review or Summarize.",
                    color = MutedColor,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill(
                label = "Copy",
                enabled = controller.aiText.isNotBlank(),
                onClick = {
                    clipboard.setText(AnnotatedString(controller.aiText))
                    controller.setNotice("Copied.")
                },
            )
            Pill(
                label = "Clear",
                enabled = controller.aiStatus != AiStatus.IDLE,
                onClick = { controller.clearAi() },
            )
        }
    }
}

// ── Helpers ────────────────────────────────────────────────────────────────

private fun clockText(ms: Long): String {
    val totalSeconds = ((ms + 999) / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}
