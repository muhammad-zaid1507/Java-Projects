import pygame
import random
import math

class Zombie:
    def __init__(self):
        # Spawn at screen edges
        edges = [
    (random.randint(0, 1900), -60),           # Top spawn
    (random.randint(0, 1900), 1000 + 60),     # Bottom spawn
    (-60, random.randint(0, 1000)),           # Left spawn
    (1900 + 60, random.randint(0, 1000))      # Right spawn
            ]

        
        self.x, self.y = random.choice(edges)

        # Load zombie sprite
        self.original_image = pygame.image.load("assets/zombie/zombie1_stand.png").convert_alpha()
        self.original_image = pygame.transform.scale(self.original_image, (45, 45))

        self.image = self.original_image
        self.speed = 2.5

    def move(self, px, py):
        """Move zombie toward player"""
        angle = math.atan2(py - self.y, px - self.x)
        self.x += math.cos(angle) * self.speed
        self.y += math.sin(angle) * self.speed

        # Rotate zombie to face player
        rot_angle_deg = -(math.degrees(angle))  # pygame rotation is inverted
        self.image = pygame.transform.rotate(self.original_image, rot_angle_deg)

        # Fix rotation shifting
        self.rect = self.image.get_rect(center=(self.x, self.y))

    def draw(self, screen):
        screen.blit(self.image, self.rect)


 
