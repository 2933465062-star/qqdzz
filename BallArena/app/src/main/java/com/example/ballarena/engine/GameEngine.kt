package com.example.ballarena.engine

import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * 单机本地游戏引擎：实体、AI、碰撞吞噬、相机与排行。
 * 纯 Kotlin，不依赖 Android/Compose，便于单元测试与复用。
 */
class GameEngine(val playerName: String) {

    companion object {
        const val WORLD = 2800f
        const val BASE_SPEED = 6.25f
        const val MAX_PARTS = 24
        const val SPLIT_COOLDOWN = 28
        const val MERGE_DELAY = 70
        const val SPIT_COOLDOWN = 4
        const val MIN_SPLIT_MASS = 26f
        const val MIN_PART_MASS = 14f

        val AI_COLORS = listOf(
            0xFFA855F7.toInt(), 0xFF3B82F6.toInt(), 0xFFEC4899.toInt(),
            0xFFF59E0B.toInt(), 0xFF14B8A6.toInt(), 0xFFEF4444.toInt(),
            0xFF8B5CF6.toInt(), 0xFF06B6D4.toInt()
        )
        val FOOD_COLORS = listOf(
            0xFF22C55E.toInt(), 0xFF3B82F6.toInt(), 0xFFEC4899.toInt(),
            0xFFF59E0B.toInt(), 0xFF14B8A6.toInt(), 0xFF8B5CF6.toInt()
        )
    }

    var viewW = 1080f
    var viewH = 540f

    val teams = mutableListOf<Team>()
    val foods = mutableListOf<Food>()
    val viruses = mutableListOf<Virus>()
    val camera = Camera(WORLD / 2, WORLD / 2, 1f)

    var moveDx = 0f
    var moveDy = 0f
    private var time = 0

    val player: Team

    init {
        player = Team(id = "player", name = playerName.ifBlank { "你" }, color = 0xFF22C55E.toInt(), isAi = false)
        player.parts.add(Cell(id = "p0", x = WORLD / 2, y = WORLD / 2, mass = 42f, color = player.color, name = player.name, isAi = false))
        teams.add(player)

        repeat(10) { i ->
            val t = Team(id = "ai$i", name = "球球${i + 1}", color = AI_COLORS[i % AI_COLORS.size], isAi = true)
            t.parts.add(
                Cell(
                    id = "a$i",
                    x = rand(140f, WORLD - 140f),
                    y = rand(140f, WORLD - 140f),
                    mass = rand(18f, 72f),
                    color = t.color,
                    name = t.name,
                    isAi = true
                )
            )
            teams.add(t)
        }

        repeat(320) { spawnFood(false) }
        repeat(22) { spawnFood(true) }
        repeat(16) { spawnVirus() }
    }

    fun attachViewport(w: Float, h: Float) {
        viewW = w
        viewH = h
    }

    private fun rand(a: Float, b: Float) = a + Math.random().toFloat() * (b - a)

    private fun speedForMass(mass: Float) = max(2.7f, BASE_SPEED - kotlin.math.sqrt(mass) * 0.18f)

    private fun clamp(p: Cell) {
        p.x = p.r.coerceIn(p.r, WORLD - p.r)
        p.y = p.r.coerceIn(p.r, WORLD - p.r)
    }

    private fun spawnFood(gold: Boolean) {
        foods.add(
            Food(
                x = rand(60f, WORLD - 60f),
                y = rand(60f, WORLD - 60f),
                mass = if (gold) 26f else rand(6f, 10f),
                r = if (gold) 10f else rand(6f, 8f),
                color = if (gold) 0xFFFDE047.toInt() else FOOD_COLORS.random(),
                gold = gold
            )
        )
    }

    private fun spawnVirus() {
        viruses.add(Virus(x = rand(140f, WORLD - 140f), y = rand(140f, WORLD - 140f), r = rand(42f, 62f)))
    }

    private fun movePart(p: Cell, dx: Float, dy: Float, dt: Float) {
        val len = hypot(dx, dy)
        val steering = len > 0.001f
        val sx = if (steering) dx / len else 0f
        val sy = if (steering) dy / len else 0f
        val speed = speedForMass(p.mass)
        val accel = if (steering) 0.34f * dt else 0f
        p.vx += sx * accel
        p.vy += sy * accel
        val drag = if (steering) 0.94f else 0.978f
        p.vx *= drag
        p.vy *= drag
        val vmax = max(0.3f, speed * 0.58f)
        val vlen = hypot(p.vx, p.vy)
        if (vlen > vmax) {
            p.vx = p.vx / vlen * vmax
            p.vy = p.vy / vlen * vmax
        }
        p.x += p.vx * speed * dt
        p.y += p.vy * speed * dt
        clamp(p)
        p.cooldown = (p.cooldown - dt).toInt().coerceAtLeast(0)
    }

    private fun consumeFood(p: Cell) {
        val it = foods.iterator()
        while (it.hasNext()) {
            val f = it.next()
            if (hypot(p.x - f.x, p.y - f.y) < p.r + f.r) {
                p.mass += f.mass
                it.remove()
            }
        }
    }

    private fun canAbsorb(bigger: Cell, smaller: Cell) =
        bigger.mass > smaller.mass * 1.3f && bigger.r > smaller.r * 1.05f

    private fun absorb(target: Cell, source: Cell) {
        target.mass += source.mass
        source.alive = false
    }

    private fun mergeFriendly(team: Team) {
        val parts = team.aliveParts()
        for (i in parts.indices) {
            for (j in i + 1 until parts.size) {
                val a = parts[i]; val b = parts[j]
                if (a.cooldown > 0 || b.cooldown > 0) continue
                if (hypot(a.x - b.x, a.y - b.y) < min(a.r, b.r) * 0.58f) {
                    val target = if (a.mass >= b.mass) a else b
                    val source = if (target === a) b else a
                    target.mass += source.mass
                    source.alive = false
                }
            }
        }
        team.parts.removeAll { !it.alive }
    }

    fun splitTeam(team: Team, angle: Float) {
        val parts = team.aliveParts()
        val main = parts.firstOrNull { it.cooldown <= 0 } ?: return
        if (parts.size >= MAX_PARTS || main.mass < MIN_SPLIT_MASS * 2 || main.cooldown > 0) return
        val splitMass = maxOf(MIN_SPLIT_MASS, main.mass / 2)
        main.mass = splitMass
        val child = Cell(
            id = java.util.UUID.randomUUID().toString(),
            x = main.x + cos(angle) * (main.r + 34),
            y = main.y + sin(angle) * (main.r + 34),
            mass = splitMass,
            color = team.color,
            name = team.name,
            isAi = team.isAi
        )
        child.vx = cos(angle) * 8.6f
        child.vy = sin(angle) * 8.6f
        child.cooldown = MERGE_DELAY
        main.cooldown = SPLIT_COOLDOWN
        team.parts.add(child)
    }

    fun spitFromPart(p: Cell, angle: Float) {
        if (p.mass < MIN_PART_MASS + 8 || p.cooldown > 0) return
        val spit = minOf(5f, p.mass - MIN_PART_MASS)
        p.mass -= spit
        p.cooldown = SPIT_COOLDOWN
        foods.add(
            Food(
                x = p.x + cos(angle) * (p.r + 14),
                y = p.y + sin(angle) * (p.r + 14),
                mass = spit,
                r = 6f,
                color = 0xFF22C55E.toInt(),
                gold = false
            )
        )
    }

    private fun chooseAi(team: Team): Pair<Float, Float> {
        val main = team.aliveParts().firstOrNull() ?: return Pair(0f, 0f)
        var predator: Cell? = null
        var predatorDist = Float.MAX_VALUE
        teams.forEach { other ->
            if (other.id == team.id) return@forEach
            other.parts.forEach { op ->
                if (!op.alive) return@forEach
                val d = hypot(main.x - op.x, main.y - op.y)
                if (op.mass > main.mass * 1.18f && d < predatorDist) { predator = op; predatorDist = d }
            }
        }
        if (predator != null && predatorDist < 300f) {
            val px = predator!!.x; val py = predator!!.y
            return Pair(main.x - px, main.y - py)
        }
        var prey: Cell? = null
        var preyDist = Float.MAX_VALUE
        teams.forEach { other ->
            if (other.id == team.id) return@forEach
            other.parts.forEach { op ->
                if (!op.alive) return@forEach
                val d = hypot(main.x - op.x, main.y - op.y)
                if (main.mass > op.mass * 1.25f && d < 380f && d < preyDist) { prey = op; preyDist = d }
            }
        }
        if (prey != null) return Pair(prey!!.x - main.x, prey!!.y - main.y)
        var target: Food? = null
        var targetDist = Float.MAX_VALUE
        foods.forEach { f ->
            val d = hypot(main.x - f.x, main.y - f.y)
            if (d < targetDist) { target = f; targetDist = d }
        }
        return if (target != null) Pair(target!!.x - main.x, target!!.y - main.y) else Pair(rand(-1f, 1f), rand(-1f, 1f))
    }

    private fun collideTeams() {
        for (i in teams.indices) {
            val a = teams[i]
            for (j in i + 1 until teams.size) {
                val b = teams[j]
                a.aliveParts().forEach { ap ->
                    b.aliveParts().forEach { bp ->
                        val d = hypot(ap.x - bp.x, ap.y - bp.y)
                        if (d > ap.r + bp.r * 0.72f) return@forEach
                        when {
                            canAbsorb(ap, bp) -> absorb(ap, bp)
                            canAbsorb(bp, ap) -> absorb(bp, ap)
                        }
                    }
                }
            }
        }
        teams.forEach { team ->
            team.parts.removeAll { !it.alive }
            if (!team.alive) {
                if (team.isAi) {
                    val spotX = rand(140f, WORLD - 140f); val spotY = rand(140f, WORLD - 140f)
                    team.parts.add(Cell(id = java.util.UUID.randomUUID().toString(), x = spotX, y = spotY, mass = rand(18f, 42f), color = team.color, name = team.name, isAi = true))
                }
            }
        }
    }

    private fun virusContact(p: Cell) {
        viruses.forEach { v ->
            if (hypot(p.x - v.x, p.y - v.y) < p.r + v.r * 0.72f) {
                val spikeMass = v.r * 1.28f
                if (p.mass > spikeMass && p.r > v.r * 0.92f) {
                    p.mass += spikeMass
                    v.x = rand(140f, WORLD - 140f); v.y = rand(140f, WORLD - 140f)
                }
            }
        }
    }

    fun update(dt: Float) {
        time++

        player.aliveParts().forEach { p ->
            movePart(p, moveDx, moveDy, dt)
            consumeFood(p)
            virusContact(p)
        }
        mergeFriendly(player)

        teams.filter { it.isAi }.forEach { team ->
            val (dx, dy) = chooseAi(team)
            team.aliveParts().forEach { p ->
                movePart(p, dx, dy, dt)
                consumeFood(p)
                virusContact(p)
            }
            mergeFriendly(team)
        }

        collideTeams()

        if (foods.size < 220 && Math.random() > 0.5) spawnFood(false)
        if (foods.count { it.gold } < 20 && Math.random() > 0.75) spawnFood(true)
        if (viruses.size < 16 && Math.random() > 0.9) spawnVirus()

        updateCamera()
    }

    private fun updateCamera() {
        val main = player.aliveParts().firstOrNull() ?: return
        camera.zoom = max(0.58f, min(1f, 1.12f - kotlin.math.sqrt(main.mass) * 0.018f))
        camera.x = (main.x - viewW / camera.zoom / 2).coerceIn(0f, WORLD - viewW / camera.zoom)
        camera.y = (main.y - viewH / camera.zoom / 2).coerceIn(0f, WORLD - viewH / camera.zoom)
    }

    fun leaderboard(): List<Pair<String, Float>> =
        teams.filter { it.alive }.sortedByDescending { it.mass }.map { it.name to it.mass }

    fun playerMass(): Float = player.mass

    fun isPlayerDead(): Boolean = !player.alive
}
