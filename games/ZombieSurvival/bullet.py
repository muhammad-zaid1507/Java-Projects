import pygame
import math

class Bullet:
    def __init__(self, x, y, mx, my):
        self.x = x
        self.y = y

        dx = mx - x
        dy = my - y
        dist = math.hypot(dx, dy)
        if dist == 0:
            dist = 1

        self.vx = dx / dist * 10
        self.vy = dy / dist * 10

    def move(self):
        self.x += self.vx
        self.y += self.vy

    def draw(self, screen):
        pygame.draw.circle(screen, (255, 255, 0), (int(self.x), int(self.y)), 5)
