"""Prints the height of the middle of the blue "Read at" button in a raw Android screenshot."""
import struct, sys

data = open(sys.argv[1], "rb").read()
w, h = struct.unpack("<II", data[:8])
pixels = data[len(data) - w * h * 4:]
run = 0
for y in range(h):
    at = (y * w + w * 8 // 100) * 4  # just inside the button's left edge, before its text
    if all(abs(a - b) < 12 for a, b in zip(pixels[at:at + 3], (0x17, 0x46, 0xd1))):
        run += 1
    elif run > h // 50:
        print(y - run // 2)
        break
    else:
        run = 0
else:
    sys.exit("no button found")
