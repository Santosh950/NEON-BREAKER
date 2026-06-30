**Neon Breaker** is a classic brick-breaker (Breakout-style) arcade game built as a single Java Swing application. Here's what it actually is and how it works:

**Core gameplay**
A paddle sits at the bottom of the screen, controlled by your mouse or the left/right arrow keys. A ball bounces around the screen, and your job is to keep hitting it back up with the paddle so it smashes into a grid of colored bricks above. Each brick you hit disappears and adds 10 points to your score. If the ball falls past your paddle without being hit, you lose one of your 3 lives. Clear every brick on the screen and you advance to the next level, where the ball moves a bit faster and a fresh set of bricks appears.

**What makes it "Neon"**
Visually, everything — the paddle, the ball, and each brick — has a soft glowing aura around it (created by layering semi-transparent rectangles/circles behind the real shape), giving it that arcade neon-sign look against a dark purple background. When a brick gets destroyed, a small burst of colored particles explodes outward and fades, like a tiny firework.

**Under the hood**
It's written entirely in Java using `javax.swing` and `java.awt` — no external libraries or game engines. A `Timer` runs the game loop ~60 times per second, updating ball physics (bounce angles off walls/paddle/bricks) and redrawing everything each frame via custom `paintComponent` graphics code. It's a self-contained `.java` file: compile with `javac`, run with `java`, and a window pops up.

**End state**
Lose all 3 lives → "Game Over" screen with your final score. Clear all levels (or in this version, just keep progressing through levels) → you keep playing until you run out of lives, since difficulty just ramps up rather than having a fixed "win" level.

In short: it's a fun, self-contained, visually polished take on the 1976 Breakout formula, built as a way to demonstrate a real working Java desktop game rather than just a script.
