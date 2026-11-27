
from PIL import Image, ImageDraw
from pathlib import Path

BASE = Path(__file__).parent / "src" / "main" / "resources" / "images" / "zombies"
BASE.mkdir(parents=True, exist_ok=True)

def create_zombie(frame=0):
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    # Animation movement
    leg_shift = [-2, 0, 2, 0][frame]
    arm_shift = [1, -1, 1, -1][frame]

    # Legs
    d.rectangle((10, 23 + leg_shift, 14, 29 + leg_shift), fill="#26352b")
    d.rectangle((18, 23 - leg_shift, 22, 29 - leg_shift), fill="#26352b")

    # Feet
    d.rectangle((9, 27 + leg_shift, 14, 30 + leg_shift), fill="#171f1a")
    d.rectangle((18, 27 - leg_shift, 23, 30 - leg_shift), fill="#171f1a")

    # Arms
    d.rectangle((5, 13 + arm_shift, 10, 22), fill="#557d43")
    d.rectangle((22, 13 - arm_shift, 27, 22), fill="#557d43")

    # Hands
    d.rectangle((4, 20, 9, 24), fill="#789b54")
    d.rectangle((23, 20, 28, 24), fill="#789b54")

    # Main body outline
    d.rectangle((9, 10, 23, 24), fill="#202d22")

    # Torso
    d.rectangle((10, 11, 22, 23), fill="#526f3d")
    d.rectangle((12, 12, 20, 21), fill="#66864a")

    # Torn shirt details
    d.rectangle((11, 19, 14, 22), fill="#394d32")
    d.rectangle((18, 17, 21, 20), fill="#394d32")

    # Neck
    d.rectangle((14, 7, 18, 12), fill="#7c9b55")

    # Head outline
    d.rectangle((9, 2, 23, 13), fill="#20291e")

    # Head
    d.rectangle((10, 3, 22, 12), fill="#8cae5e")
    d.rectangle((12, 1, 20, 4), fill="#8cae5e")

    # Hair
    d.rectangle((10, 2, 22, 4), fill="#35452d")
    d.rectangle((11, 1, 14, 3), fill="#35452d")

    # Eyes
    d.rectangle((12, 6, 14, 8), fill="#d9df9a")
    d.rectangle((18, 6, 20, 8), fill="#d9df9a")

    # Pupils
    d.point((13, 7), fill="#9e2525")
    d.point((19, 7), fill="#9e2525")

    # Mouth
    d.rectangle((14, 10, 18, 11), fill="#462c25")

    # Blood mark
    d.point((21, 9), fill="#9c2929")

    return img


# Static zombie
create_zombie(0).save(BASE / "zombie.png")

# Four walking animation frames
for i in range(4):
    create_zombie(i).save(BASE / f"zombie_{i}.png")

print("Zombie artwork regenerated successfully!")
print("Created zombie.png and four animation frames.")
