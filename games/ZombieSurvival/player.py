import pygame
import math

class Player:
    def __init__(self):
        self.x = 400
        self.y = 300
        self.speed = 5

        # Load sprite
        self.original_image = pygame.image.load("assets/player/manBlue_gun.png")
        self.original_image = pygame.transform.scale(self.original_image, (45, 45))
        self.image = self.original_image
        self.rect = self.image.get_rect(center=(self.x, self.y))

    def move(self, keys):
        if keys[pygame.K_w] or keys[pygame.K_UP]: 
            self.y -= self.speed
        if keys[pygame.K_s] or keys[pygame.K_DOWN]: 
            self.y += self.speed
        if keys[pygame.K_a] or keys[pygame.K_LEFT]: 
            self.x -= self.speed
        if keys[pygame.K_d] or keys[pygame.K_RIGHT]: 
            self.x += self.speed

        self.rect.center = (self.x, self.y)

    def rotate_towards_mouse(self):
        mx, my = pygame.mouse.get_pos()

        # angle between player and mouse
        angle = math.degrees(math.atan2(my - self.y, mx - self.x))

        # rotate sprite
        self.image = pygame.transform.rotate(self.original_image, -angle)
        self.rect = self.image.get_rect(center=self.rect.center)

    def draw(self, screen):
        screen.blit(self.image, self.rect)

            