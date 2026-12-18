from pathlib import Path
from PIL import Image, ImageChops, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
INK = '#09090B'
RIM = '#D9D3EA'
VIOLET_LIGHT = '#B1A3CF'
VIOLET = '#796A9D'
VIOLET_SHADOW = '#52466C'
VIOLET_EDGE = '#362D48'
DARK = '#241E36'
GOLD_HIGHLIGHT = '#FFE8A0'
GOLD = '#F2BB4A'
GOLD_SHADOW = '#A97326'

def icon16():
    art = Image.new('RGBA',(16,16))
    d = ImageDraw.Draw(art)
    d.polygon([(1,5),(3,3),(11,3),(13,5),(13,11),(11,13),(1,13)], fill=INK)
    d.polygon([(2,5),(4,4),(11,4),(12,5),(3,5)],fill=RIM)
    d.rectangle((2,6,11,8),fill=VIOLET)
    d.line([(2,6),(11,6)],fill=VIOLET_LIGHT)
    d.rectangle((2,9,11,12),fill=VIOLET_SHADOW)
    d.line([(2,9),(11,9)],fill=DARK)
    d.rectangle((5,8,6,9),fill=GOLD_HIGHLIGHT)
    d.line([(12,6),(12,11)],fill=VIOLET_EDGE)
    d.polygon([(9,7),(12,7),(14,9),(14,11),(14,12),(14,14),(13,14),(11,13),(9,13),(7,11),(7,9)],fill=INK)
    d.line([(11,11),(13,13)],fill=GOLD_SHADOW,width=2)
    d.point((13,13),fill=GOLD)
    d.ellipse((8,8,13,12),fill=GOLD)
    d.ellipse((9,9,12,11),fill=DARK)
    d.point((10,9),fill=VIOLET_LIGHT)
    d.line([(9,8),(11,8)],fill=GOLD_HIGHLIGHT)
    return art

def icon32():
    art = Image.new('RGBA',(32,32))
    d = ImageDraw.Draw(art)
    d.polygon([(2,8),(7,4),(24,4),(27,7),(27,23),(23,27),(2,27)],fill=INK)
    d.polygon([(3,9),(8,5),(24,5),(26,7),(22,10),(3,10)],fill=VIOLET_LIGHT)
    d.line([(8,5),(24,5)],fill=RIM)
    d.line([(5,8),(22,8),(25,6)],fill=VIOLET)
    d.polygon([(3,11),(22,11),(22,24),(21,26),(3,26)],fill=VIOLET_SHADOW)
    d.rectangle((4,11,21,15),fill=VIOLET)
    d.line([(3,11),(22,11)],fill=RIM)
    d.line([(3,16),(22,16)],fill=DARK,width=2)
    d.line([(4,18),(21,18)],fill=VIOLET)
    d.line([(4,24),(18,24)],fill=VIOLET_EDGE)
    d.line([(4,25),(18,25)],fill=DARK)
    d.line([(4,19),(4,23)],fill=VIOLET)
    d.polygon([(23,11),(26,8),(26,22),(23,25)],fill=VIOLET_EDGE)
    d.line([(23,16),(26,13)],fill=DARK,width=2)
    d.line([(23,12),(25,10)],fill=VIOLET)
    d.rectangle((10,14,14,20),fill=DARK)
    d.rectangle((11,14,13,19),fill=GOLD)
    d.line([(11,14),(13,14)],fill=GOLD_HIGHLIGHT)
    d.rectangle((12,18,12,19),fill=GOLD_SHADOW)
    d.line([(24,24),(28,28)],fill=INK,width=7)
    d.line([(24,24),(28,28)],fill=GOLD_SHADOW,width=4)
    d.line([(25,24),(28,27)],fill=GOLD,width=2)
    d.point((28,27),fill=GOLD_HIGHLIGHT)
    d.ellipse((15,11,30,26),fill=INK)
    d.ellipse((16,12,29,25),fill=GOLD_SHADOW)
    d.ellipse((16,12,28,24),fill=GOLD)
    d.arc((16,12,28,24),184,284,fill=GOLD_HIGHLIGHT,width=2)
    d.ellipse((19,15,26,22),fill=DARK)
    d.line([(20,17),(21,16),(22,16)],fill=VIOLET_LIGHT)
    d.line([(22,22),(24,22),(26,20)],fill=VIOLET_EDGE)
    return art

def outputs():
    for path,master,size in [
        ('docs/media/icon-16.png',icon16(),16),
        ('docs/media/icon-32.png',icon32(),32),
        ('src/client/resources/assets/storagefinder/icon.png',icon32(),128),
        ('icon.png',icon32(),192),
    ]:
        yield ROOT/path, master.resize((size,size),Image.Resampling.NEAREST)

def verify(path, expected):
    with Image.open(path) as actual:
        if actual.mode != 'RGBA' or actual.size != expected.size:
            raise ValueError(f'Unexpected format or dimensions: {path}')
        if any(channel.getbbox() for channel in ImageChops.difference(actual,expected).split()):
            raise ValueError(f'Icon differs from master: {path}')

if __name__ == '__main__':
    import argparse
    parser=argparse.ArgumentParser()
    parser.add_argument('--check',action='store_true')
    check=parser.parse_args().check
    for path, icon in outputs():
        if not check:
            icon.save(path,optimize=True)
        verify(path, icon)
