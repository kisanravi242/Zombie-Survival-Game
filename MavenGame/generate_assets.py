
from PIL import Image, ImageDraw
from pathlib import Path
import random

# ==========================================
# PROJECT PATHS AND FOLDERS
# ==========================================

BASE = (
    Path(__file__).parent
    / "src"
    / "main"
    / "resources"
    / "images"
)

FOLDERS = [
    "buildings",
    "environment",
    "vehicles",
    "player",
    "zombies",
    "weapons",
    "effects"
]

for folder in FOLDERS:
    (BASE / folder).mkdir(parents=True, exist_ok=True)


# ==========================================
# HELPER FUNCTIONS
# ==========================================

def new_image(size, color=(0, 0, 0, 0)):
    return Image.new("RGBA", size, color)


def save(image, folder, filename):
    path = BASE / folder / filename
    image.save(path)
    print("Created:", path)


def rect(draw, xy, color, outline=None, width=1):
    draw.rectangle(xy, fill=color, outline=outline, width=width)


# ==========================================
# ENVIRONMENT ASSETS
# ==========================================

# Grass
img = new_image((32, 32), (65, 105, 55, 255))
d = ImageDraw.Draw(img)

random.seed(10)

for _ in range(35):
    x = random.randint(1, 30)
    y = random.randint(1, 30)

    d.point(
        (x, y),
        fill=random.choice([
            (85, 125, 65),
            (48, 85, 43),
            (105, 135, 65)
        ])
    )

save(img, "environment", "grass.png")


# Road
img = new_image((32, 32), (55, 57, 60, 255))
d = ImageDraw.Draw(img)

d.line((0, 3, 32, 3), fill=(75, 77, 78), width=1)
d.line((0, 28, 32, 28), fill=(35, 37, 40), width=2)
d.line((5, 16, 12, 16), fill=(190, 175, 110), width=2)
d.line((21, 16, 28, 16), fill=(190, 175, 110), width=2)

save(img, "environment", "road.png")


# Water
img = new_image((32, 32), (35, 90, 135, 255))
d = ImageDraw.Draw(img)

for y in range(3, 32, 7):
    d.line(
        (random.randint(0, 5), y,
         random.randint(15, 30), y),
        fill=(65, 135, 175),
        width=1
    )

d.line((5, 7, 13, 7), fill=(110, 175, 195))
d.line((18, 21, 27, 21), fill=(100, 165, 190))

save(img, "environment", "water.png")


# Bridge
img = new_image((96, 64))
d = ImageDraw.Draw(img)

rect(d, (0, 5, 95, 58), (95, 72, 48), (45, 39, 32), 3)

for x in range(5, 96, 12):
    d.line((x, 8, x, 56), fill=(125, 95, 60), width=2)

d.line((0, 5, 95, 5), fill=(165, 135, 90), width=4)
d.line((0, 58, 95, 58), fill=(55, 45, 35), width=4)

save(img, "environment", "bridge.png")


# Tree
img = new_image((64, 64))
d = ImageDraw.Draw(img)

d.ellipse((23, 39, 42, 60), fill=(75, 48, 28))
d.ellipse((8, 9, 43, 44), fill=(25, 75, 35), outline=(18, 48, 24))
d.ellipse((19, 3, 55, 39), fill=(40, 105, 45), outline=(18, 55, 25))
d.ellipse((3, 23, 35, 51), fill=(50, 115, 48), outline=(18, 55, 25))
d.rectangle((26, 35, 36, 56), fill=(100, 65, 35))
d.rectangle((14, 20, 24, 25), fill=(75, 145, 60))
d.rectangle((39, 13, 47, 19), fill=(75, 145, 60))

save(img, "environment", "tree.png")


# ==========================================
# BUILDINGS
# ==========================================

def make_building(name, wall, roof, sign_color, sign_text):

    img = new_image((112, 96))
    d = ImageDraw.Draw(img)

    # Shadow
    rect(d, (8, 12, 106, 91), (20, 22, 22))

    # Building and roof
    rect(d, (5, 5, 101, 84), wall, (25, 25, 25), 3)
    rect(d, (10, 10, 96, 78), roof, (35, 35, 35), 2)

    # Roof details
    rect(d, (16, 15, 89, 19), (115, 115, 105))
    rect(d, (16, 67, 89, 72), (45, 45, 45))

    # Windows
    for x in (19, 42, 66):
        rect(d, (x, 27, x + 12, 42),
             (30, 55, 65), (15, 20, 25), 2)

        d.line((x + 6, 28, x + 6, 41), fill=(100, 125, 125))
        d.line((x + 1, 34, x + 11, 34), fill=(100, 125, 125))

    # Entrance
    rect(d, (46, 53, 65, 79),
         (75, 48, 30), (25, 20, 15), 2)

    d.point((61, 66), fill=(230, 195, 90))

    # Signboard
    rect(d, (26, 2, 85, 12), sign_color, (25, 25, 25), 1)
    d.text((30, 4), sign_text, fill=(255, 255, 220))

    save(img, "buildings", name + ".png")


make_building(
    "house",
    (130, 105, 75),
    (95, 65, 45),
    (80, 50, 30),
    "HOME"
)

make_building(
    "hospital",
    (185, 185, 170),
    (115, 125, 120),
    (130, 35, 35),
    "HOSPITAL"
)

make_building(
    "police_station",
    (105, 125, 140),
    (55, 75, 90),
    (30, 55, 100),
    "POLICE"
)

make_building(
    "apartment",
    (125, 115, 105),
    (75, 75, 75),
    (90, 75, 60),
    "APARTMENTS"
)

make_building(
    "shop",
    (155, 125, 85),
    (100, 75, 45),
    (145, 65, 30),
    "MARKET"
)


# ==========================================
# VEHICLES
# ==========================================

def make_vehicle(filename, body, glass):

    img = new_image((72, 48))
    d = ImageDraw.Draw(img)

    # Wheels
    rect(d, (10, 5, 19, 43), (15, 15, 15))
    rect(d, (52, 5, 61, 43), (15, 15, 15))

    # Body
    rect(d, (8, 8, 63, 39), body, (20, 20, 20), 2)
    rect(d, (20, 11, 51, 35), glass, (25, 25, 25), 2)

    # Lights
    rect(d, (11, 11, 16, 35), (180, 175, 130))
    rect(d, (57, 12, 61, 17), (200, 55, 40))
    rect(d, (57, 30, 61, 35), (200, 55, 40))

    # Roof highlight
    d.line((23, 14, 48, 14), fill=(190, 200, 200), width=2)

    save(img, "vehicles", filename)


make_vehicle("car.png", (100, 85, 65), (45, 65, 75))
make_vehicle("ambulance.png", (210, 210, 195), (45, 70, 80))
make_vehicle("police_car.png", (35, 45, 65), (55, 75, 85))


# ==========================================
# PLAYER STATIC SPRITE
# ==========================================

img = new_image((32, 32))
d = ImageDraw.Draw(img)

d.ellipse((5, 24, 27, 30), fill=(20, 20, 20, 130))
rect(d, (9, 11, 23, 25), (45, 90, 145), (15, 30, 60), 2)

d.ellipse(
    (10, 3, 22, 15),
    fill=(195, 150, 115),
    outline=(65, 45, 35)
)

rect(d, (11, 4, 21, 7), (45, 35, 30))
rect(d, (5, 13, 10, 22), (100, 75, 40), (35, 30, 20))
rect(d, (10, 24, 15, 30), (45, 40, 35))
rect(d, (18, 24, 23, 30), (45, 40, 35))

save(img, "player", "player.png")


# ==========================================
# ZOMBIE STATIC SPRITE
# ==========================================

img = new_image((32, 32))
d = ImageDraw.Draw(img)

d.ellipse((5, 24, 27, 30), fill=(20, 20, 20, 130))
rect(d, (8, 12, 24, 25), (75, 105, 55), (25, 45, 25))

d.ellipse(
    (9, 3, 23, 16),
    fill=(115, 145, 75),
    outline=(40, 60, 30)
)

d.point((13, 9), fill=(190, 35, 25))
d.point((19, 9), fill=(190, 35, 25))

rect(d, (9, 17, 13, 21), (100, 45, 40))
rect(d, (9, 24, 15, 30), (55, 65, 40))
rect(d, (18, 24, 24, 30), (55, 65, 40))

save(img, "zombies", "zombie.png")


# ==========================================
# PLAYER WALKING ANIMATION
# ==========================================

def create_player_frame(frame):

    img = new_image((32, 32))
    d = ImageDraw.Draw(img)

    # Shadow
    d.ellipse((5, 24, 27, 30), fill=(20, 20, 20, 100))

    # Backpack
    rect(d, (5, 12, 10, 22), (100, 75, 40), (35, 30, 20))

    # Body
    rect(d, (10, 11, 22, 24), (45, 90, 145), (15, 30, 60))

    # Arms
    arm_shift = [-2, 0, 2, 0][frame]

    rect(
        d,
        (6, 13 + arm_shift, 10, 20 + arm_shift),
        (195, 150, 115)
    )

    rect(
        d,
        (22, 13 - arm_shift, 26, 20 - arm_shift),
        (195, 150, 115)
    )

    # Head
    d.ellipse(
        (10, 3, 22, 15),
        fill=(195, 150, 115),
        outline=(65, 45, 35)
    )

    rect(d, (11, 4, 21, 7), (45, 35, 30))

    # Legs
    leg_shift = [-2, 0, 2, 0][frame]

    rect(d, (10, 23, 15, 29 + leg_shift), (45, 40, 35))
    rect(d, (18, 23, 23, 29 - leg_shift), (45, 40, 35))

    return img


# ==========================================
# ZOMBIE WALKING ANIMATION
# ==========================================

def create_zombie_frame(frame):

    img = new_image((32, 32))
    d = ImageDraw.Draw(img)

    # Shadow
    d.ellipse((5, 24, 27, 30), fill=(20, 20, 20, 100))

    # Body
    rect(d, (8, 12, 24, 25),
         (75, 105, 55), (25, 45, 25))

    # Arms
    arm_shift = [-2, 0, 2, 0][frame]

    rect(
        d,
        (3, 13 + arm_shift, 9, 18 + arm_shift),
        (115, 145, 75)
    )

    rect(
        d,
        (23, 13 - arm_shift, 29, 18 - arm_shift),
        (115, 145, 75)
    )

    # Head
    d.ellipse(
        (9, 3, 23, 16),
        fill=(115, 145, 75),
        outline=(40, 60, 30)
    )

    # Eyes
    d.point((13, 9), fill=(190, 35, 25))
    d.point((19, 9), fill=(190, 35, 25))

    # Mouth
    rect(d, (13, 13, 19, 15), (35, 25, 20))

    # Torn clothes
    rect(d, (9, 18, 13, 22), (100, 45, 40))

    # Legs
    leg_shift = [-2, 0, 2, 0][frame]

    rect(d, (9, 24, 15, 29 + leg_shift), (55, 65, 40))
    rect(d, (18, 24, 24, 29 - leg_shift), (55, 65, 40))

    return img


# ==========================================
# GENERATE ALL ANIMATION FRAMES
# ==========================================

for frame in range(4):

    # Player frame
    player_frame = create_player_frame(frame)

    save(
        player_frame,
        "player",
        f"player_{frame}.png"
    )

    # Zombie frame
    zombie_frame = create_zombie_frame(frame)

    save(
        zombie_frame,
        "zombies",
        f"zombie_{frame}.png"
    )


# ==========================================
# FINISHED
# ==========================================

print("\n================================")
print("ALL ASSETS GENERATED SUCCESSFULLY")
print("================================")
print("Buildings: 5")
print("Environment: 5")
print("Vehicles: 3")
print("Player: 1 static + 4 animation frames")
print("Zombie: 1 static + 4 animation frames")
print("\nImages saved in:")
print(BASE)
