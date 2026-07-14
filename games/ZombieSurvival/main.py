import pygame
from zombie import Zombie
from bullet import Bullet
from player import Player

# =====================
# INIT
# =====================
pygame.init()

WIDTH = 1900 
HEIGHT = 1000

# SOUNDS
gun_sound = pygame.mixer.Sound("assets/sounds/gun_fire.wav")

screen = pygame.display.set_mode((WIDTH, HEIGHT))
pygame.display.set_caption("Zombie Survival")

clock = pygame.time.Clock()

# =====================
# LOAD BACKGROUND
# =====================
background = pygame.image.load("assets/bg/background.png")
background = pygame.transform.scale(background, (WIDTH, HEIGHT))

# =====================
# GAME OBJECTS
# =====================
player = Player()
player_health = 10

# ====== MUSIC ======
pygame.mixer.music.load("assets/sfx/bgm.wav")
pygame.mixer.music.set_volume(0.4)
pygame.mixer.music.play(-1)

zombies = []
bullets = []
spawn_timer = 0

score = 0
font = pygame.font.SysFont(None, 36)

running = True

# =====================
# GAME LOOP
# =====================
while running:
    clock.tick(60)

    # -------- EVENTS --------
    for event in pygame.event.get():
        if event.type == pygame.QUIT:
            running = False

        # SHOOT
        if event.type == pygame.MOUSEBUTTONDOWN:
            mx, my = pygame.mouse.get_pos()
            bullets.append(Bullet(player.x, player.y, mx, my))
            gun_sound.play()          # 🔫 SHOOT SOUND

    # -------- DRAW BACKGROUND --------
    screen.blit(background, (0, 0))

    # -------- SPAWN ZOMBIES --------
    spawn_timer += 1
    if spawn_timer > 120:
        zombies.append(Zombie())
        spawn_timer = 0

    # -------- PLAYER --------
    keys = pygame.key.get_pressed()
    player.move(keys)
    player.rotate_towards_mouse()
    player.draw(screen)

    # HEALTH DISPLAY
    health_text = font.render(f"Health: {player_health}", True, (255, 0, 0))
    screen.blit(health_text, (10, 50))

    # -------- ZOMBIES --------
    for zombie in zombies[:]:
        zombie.move(player.x, player.y)
        zombie.draw(screen)

        # Zombie hits player
        player_rect = pygame.Rect(player.x - 15, player.y - 15, 30, 30)
        zombie_rect = pygame.Rect(zombie.x, zombie.y, 30, 30)

        if zombie_rect.colliderect(player_rect):
            zombies.remove(zombie)
            player_health -= 1

    # -------- BULLETS --------
    for bullet in bullets[:]:
        bullet.move()
        bullet.draw(screen)

        # Remove off-screen bullets
        if bullet.x < 0 or bullet.x > WIDTH or bullet.y < 0 or bullet.y > HEIGHT:
            bullets.remove(bullet)
            continue

        # Bullet hits zombie
        bullet_rect = pygame.Rect(bullet.x - 5, bullet.y - 5, 10, 10)

        for zombie in zombies[:]:
            zombie_rect = pygame.Rect(zombie.x, zombie.y, 30, 30)

            if bullet_rect.colliderect(zombie_rect):
                zombies.remove(zombie)
                if bullet in bullets:
                    bullets.remove(bullet)
                score += 1
                break

    # -------- SCORE --------
    score_text = font.render(f"Score: {score}", True, (0, 0, 0))
    screen.blit(score_text, (10, 10))

    # -------- GAME OVER --------
    if player_health <= 0:
        screen.fill((0, 0, 0))
        game_over_text = font.render("GAME OVER - Press R to Restart", True, (255, 0, 0))
        screen.blit(game_over_text, (WIDTH // 2 - 180, HEIGHT // 2))
        pygame.display.update()

        # WAIT FOR RESTART
        waiting = True
        while waiting:
            for event in pygame.event.get():
                if event.type == pygame.QUIT:
                    waiting = False
                    running = False

                if event.type == pygame.KEYDOWN:
                    if event.key == pygame.K_r:
                        # RESET GAME
                        player_health = 10
                        score = 0
                        bullets.clear()
                        zombies.clear()
                        waiting = False

    pygame.display.update()

pygame.quit()
 






