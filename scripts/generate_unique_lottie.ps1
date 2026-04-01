$lottiePath = "D:\Masken-App\app\src\main\assets\lottie"
New-Item -ItemType Directory -Force -Path $lottiePath | Out-Null

$gifts = @(
    @{ id='gift-01'; name='Teamherz'; op=90; style='heart'; c1='#FF4D6D'; c2='#FFE15A'; amp=20; shape='el' },
    @{ id='gift-02'; name='Rose'; op=150; style='petal'; c1='#FF6FAF'; c2='#FFB3D9'; amp=30; shape='el' },
    @{ id='gift-03'; name='Kabel-Krone'; op=240; style='crown'; c1='#FF00AA'; c2='#00FF9F'; amp=55; shape='sr' },
    @{ id='gift-04'; name='Neon-Kuss'; op=168; style='kiss'; c1='#FF2D95'; c2='#FF8AC4'; amp=28; shape='el' },
    @{ id='gift-05'; name='Sticker-Bombe'; op=180; style='sticker'; c1='#FFE15A'; c2='#FF00AA'; amp=32; shape='rc' },
    @{ id='gift-06'; name='Giftgruene Flamme'; op=192; style='flame'; c1='#00FF9F'; c2='#9BFF7A'; amp=36; shape='el' },
    @{ id='gift-07'; name='Bass-Kabel'; op=192; style='bass'; c1='#00E6FF'; c2='#7A7AFF'; amp=36; shape='rc' },
    @{ id='gift-08'; name='Maskenblitz'; op=210; style='flash'; c1='#FFFFFF'; c2='#FF00AA'; amp=40; shape='el' },
    @{ id='gift-09'; name='XLR-Wurfstern'; op=216; style='star'; c1='#FF00AA'; c2='#FFE15A'; amp=42; shape='sr' },
    @{ id='gift-10'; name='Neon-Wolf'; op=240; style='wolf'; c1='#00FF9F'; c2='#7ED9FF'; amp=48; shape='el' },
    @{ id='gift-11'; name='Mafia-Siegel'; op=252; style='seal'; c1='#8B1A1A'; c2='#FF00AA'; amp=50; shape='rc' },
    @{ id='gift-12'; name='Kabel-Drill'; op=264; style='drill'; c1='#00FF9F'; c2='#FF00AA'; amp=52; shape='el' },
    @{ id='gift-13'; name='Roast-Kanone'; op=288; style='blast'; c1='#FF6B00'; c2='#FF00AA'; amp=56; shape='rc' },
    @{ id='gift-14'; name='Mafia-Krone'; op=300; style='goldcrown'; c1='#F7C948'; c2='#FF00AA'; amp=58; shape='sr' },
    @{ id='gift-15'; name='Skull-Equalizer'; op=312; style='eq'; c1='#F1F1F1'; c2='#00FF9F'; amp=60; shape='rc' },
    @{ id='gift-16'; name='Doppel-Maske'; op=336; style='dualmask'; c1='#00FF9F'; c2='#FF00AA'; amp=62; shape='el' },
    @{ id='gift-17'; name='Signal-Raptor'; op=348; style='raptor'; c1='#B3FF00'; c2='#00D4FF'; amp=64; shape='sr' },
    @{ id='gift-18'; name='Neon-Panzer'; op=360; style='tank'; c1='#00FF9F'; c2='#B3B3B3'; amp=66; shape='rc' },
    @{ id='gift-19'; name='Kabel-Tornado'; op=372; style='tornado'; c1='#00FF9F'; c2='#FF00AA'; amp=68; shape='el' },
    @{ id='gift-20'; name='Boss-Convoy'; op=390; style='convoy'; c1='#FFD166'; c2='#FF00AA'; amp=70; shape='rc' },
    @{ id='gift-21'; name='Verhoer-Thron'; op=420; style='throne'; c1='#FF00AA'; c2='#00FF9F'; amp=74; shape='sr' },
    @{ id='gift-22'; name='Daten-Haifisch'; op=432; style='shark'; c1='#00D1FF'; c2='#00FF9F'; amp=76; shape='el' },
    @{ id='gift-23'; name='Mafia-Orbit'; op=450; style='orbit'; c1='#FF00AA'; c2='#00FF9F'; amp=80; shape='el' },
    @{ id='gift-24'; name='XLR-Apokalypse'; op=480; style='apocalypse'; c1='#FF0033'; c2='#00FF9F'; amp=84; shape='sr' }
)

function Get-ShapeJson([string]$shape, [int]$size) {
    if ($shape -eq 'sr') {
        $inner = [int]($size * 0.45)
    return ('        {{ "ty": "sr", "p": {{ "a": 0, "k": [0, 0] }}, "s": {{ "a": 0, "k": [5, 120] }}, "r": {{ "a": 0, "k": 0 }}, "pt": {{ "a": 0, "k": 5 }}, "or": {{ "a": 0, "k": {0} }}, "ir": {{ "a": 0, "k": {1} }}, "nm": "shape_star" }},' -f $size, $inner)
    }
    if ($shape -eq 'rc') {
        $w = [int]($size * 1.3)
        $h = [int]($size * 0.85)
    return ('        {{ "ty": "rc", "p": {{ "a": 0, "k": [0, 0] }}, "s": {{ "a": 0, "k": [{0}, {1}] }}, "r": {{ "a": 0, "k": 24 }}, "nm": "shape_rect" }},' -f $w, $h)
    }
  return ('        {{ "ty": "el", "p": {{ "a": 0, "k": [0, 0] }}, "s": {{ "a": 0, "k": [{0}, {0}] }}, "nm": "shape_ellipse" }},' -f $size)
}

function Get-GiftSignature([string]$id) {
  switch ($id) {
    'gift-01' { return @{ scenePts = 4;  spinA = 120; spinB = 240; accentLen = 120; sceneScale = 1.10; accentThick = 14 } }
    'gift-02' { return @{ scenePts = 5;  spinA = 132; spinB = 264; accentLen = 128; sceneScale = 1.14; accentThick = 12 } }
    'gift-03' { return @{ scenePts = 9;  spinA = 150; spinB = 320; accentLen = 170; sceneScale = 1.28; accentThick = 16 } }
    'gift-04' { return @{ scenePts = 6;  spinA = 140; spinB = 280; accentLen = 138; sceneScale = 1.16; accentThick = 12 } }
    'gift-05' { return @{ scenePts = 7;  spinA = 145; spinB = 300; accentLen = 146; sceneScale = 1.18; accentThick = 13 } }
    'gift-06' { return @{ scenePts = 6;  spinA = 155; spinB = 316; accentLen = 154; sceneScale = 1.20; accentThick = 13 } }
    'gift-07' { return @{ scenePts = 8;  spinA = 162; spinB = 324; accentLen = 160; sceneScale = 1.22; accentThick = 14 } }
    'gift-08' { return @{ scenePts = 8;  spinA = 170; spinB = 338; accentLen = 166; sceneScale = 1.24; accentThick = 14 } }
    'gift-09' { return @{ scenePts = 10; spinA = 176; spinB = 348; accentLen = 172; sceneScale = 1.26; accentThick = 15 } }
    'gift-10' { return @{ scenePts = 7; spinA = 180; spinB = 360; accentLen = 178; sceneScale = 1.28; accentThick = 15 } }
    'gift-11' { return @{ scenePts = 9; spinA = 186; spinB = 372; accentLen = 184; sceneScale = 1.30; accentThick = 16 } }
    'gift-12' { return @{ scenePts = 9; spinA = 192; spinB = 384; accentLen = 190; sceneScale = 1.32; accentThick = 16 } }
    'gift-13' { return @{ scenePts = 8; spinA = 198; spinB = 396; accentLen = 196; sceneScale = 1.34; accentThick = 16 } }
    'gift-14' { return @{ scenePts = 11; spinA = 204; spinB = 408; accentLen = 202; sceneScale = 1.36; accentThick = 17 } }
    'gift-15' { return @{ scenePts = 10; spinA = 210; spinB = 420; accentLen = 208; sceneScale = 1.38; accentThick = 17 } }
    'gift-16' { return @{ scenePts = 11; spinA = 216; spinB = 432; accentLen = 214; sceneScale = 1.40; accentThick = 18 } }
    'gift-17' { return @{ scenePts = 12; spinA = 222; spinB = 444; accentLen = 220; sceneScale = 1.42; accentThick = 18 } }
    'gift-18' { return @{ scenePts = 10; spinA = 228; spinB = 456; accentLen = 226; sceneScale = 1.44; accentThick = 18 } }
    'gift-19' { return @{ scenePts = 12; spinA = 234; spinB = 468; accentLen = 232; sceneScale = 1.46; accentThick = 19 } }
    'gift-20' { return @{ scenePts = 9; spinA = 240; spinB = 480; accentLen = 238; sceneScale = 1.48; accentThick = 19 } }
    'gift-21' { return @{ scenePts = 13; spinA = 246; spinB = 492; accentLen = 244; sceneScale = 1.50; accentThick = 20 } }
    'gift-22' { return @{ scenePts = 12; spinA = 252; spinB = 504; accentLen = 250; sceneScale = 1.52; accentThick = 20 } }
    'gift-23' { return @{ scenePts = 14; spinA = 258; spinB = 516; accentLen = 258; sceneScale = 1.54; accentThick = 20 } }
    'gift-24' { return @{ scenePts = 15; spinA = 266; spinB = 540; accentLen = 270; sceneScale = 1.58; accentThick = 22 } }
    default { return @{ scenePts = 8; spinA = 180; spinB = 360; accentLen = 180; sceneScale = 1.25; accentThick = 14 } }
  }
}

function Get-CustomPathShapeJson([string]$id, [int]$size) {
  $n = [int]($id.Split('-')[1])
  $top = [int]($size * (0.62 + (($n % 4) * 0.05)))
  $right = [int]($size * (0.55 + (($n % 5) * 0.06)))
  $bottom = [int]($size * (0.58 + (($n % 3) * 0.07)))
  $left = [int]($size * (0.52 + (($n % 6) * 0.05)))
  $diagA = [int]($size * (0.34 + (($n % 7) * 0.03)))
  $diagB = [int]($size * (0.30 + (($n % 8) * 0.03)))

  $v = "[[0,-$top],[$diagA,-$diagB],[$right,0],[$diagA,$diagB],[0,$bottom],[-$diagB,$diagA],[-$left,0],[-$diagB,-$diagA]]"
  $zeros = "[[0,0],[0,0],[0,0],[0,0],[0,0],[0,0],[0,0],[0,0]]"

  return ('{{ "ty": "sh", "nm": "scene_path_{0}", "ks": {{ "a": 0, "k": {{ "i": {1}, "o": {1}, "v": {2}, "c": true }} }} }},' -f $id, $zeros, $v)
}

function Get-ForegroundCutoutPathJson([string]$id, [int]$size) {
  $n = [int]($id.Split('-')[1])
  $top = [int]($size * (0.36 + (($n % 5) * 0.03)))
  $right = [int]($size * (0.33 + (($n % 7) * 0.025)))
  $bottom = [int]($size * (0.31 + (($n % 6) * 0.03)))
  $left = [int]($size * (0.34 + (($n % 4) * 0.03)))
  $bite = [int]($size * (0.16 + (($n % 8) * 0.018)))

  $v = "[[0,-$top],[$bite,-$bite],[$right,0],[$bite,$bite],[0,$bottom],[-$bite,$bite],[-$left,0],[-$bite,-$bite]]"
  $zeros = "[[0,0],[0,0],[0,0],[0,0],[0,0],[0,0],[0,0],[0,0]]"

  return ('{{ "ty": "sh", "nm": "cutout_path_{0}", "ks": {{ "a": 0, "k": {{ "i": {1}, "o": {1}, "v": {2}, "c": true }} }} }},' -f $id, $zeros, $v)
}

function Get-SceneLayerJson([string]$id, [string]$style, [int]$op, [int]$size, [string]$color, [hashtable]$signature) {
    $sceneName = "scene_$style"
    $sceneType = if ($style -in @('crown','star','throne','raptor','apocalypse')) { 'sr' } elseif ($style -in @('eq','convoy','tank','sticker','blast','seal')) { 'rc' } else { 'el' }
  $scaledSize = [int]($size * $signature.sceneScale)
  $pathShape = Get-CustomPathShapeJson -id $id -size ([int]($scaledSize * 0.82))
  $cutoutPath = Get-ForegroundCutoutPathJson -id $id -size ([int]($scaledSize * 0.52))
    $shape = if ($sceneType -eq 'sr') {
    $inner = [int]($scaledSize * 0.38)
    ('{{ "ty": "sr", "p": {{ "a": 0, "k": [0, 0] }}, "s": {{ "a": 0, "k": [5, 100] }}, "r": {{ "a": 0, "k": 0 }}, "pt": {{ "a": 0, "k": {2} }}, "or": {{ "a": 0, "k": {0} }}, "ir": {{ "a": 0, "k": {1} }}, "nm": "scene_star" }}' -f $scaledSize, $inner, $signature.scenePts)
    } elseif ($sceneType -eq 'rc') {
    $w = [int]($scaledSize * 1.4)
    $h = [int]($scaledSize * 0.55)
        ('{{ "ty": "rc", "p": {{ "a": 0, "k": [0, 0] }}, "s": {{ "a": 0, "k": [{0}, {1}] }}, "r": {{ "a": 0, "k": 18 }}, "nm": "scene_rect" }}' -f $w, $h)
    } else {
    ('{{ "ty": "el", "p": {{ "a": 0, "k": [0, 0] }}, "s": {{ "a": 0, "k": [{0}, {0}] }}, "nm": "scene_ellipse" }}' -f $scaledSize)
    }

    $half = [int]($op / 2)
    return @"
    {
      "ddd": 0,
      "ind": 2,
      "ty": 4,
      "nm": "$sceneName",
      "ks": {
        "o": { "a": 1, "k": [
          { "t": 0, "s": [0] },
          { "t": 18, "s": [90] },
          { "t": $op, "s": [0] }
        ] },
        "r": { "a": 1, "k": [
          { "t": 0, "s": [-18] },
          { "t": $half, "s": [22] },
          { "t": $op, "s": [-24] }
        ] },
        "p": { "a": 0, "k": [540, 540, 0] },
        "a": { "a": 0, "k": [0, 0, 0] },
        "s": { "a": 1, "k": [
          { "t": 0, "s": [45, 45, 100] },
          { "t": $half, "s": [115, 115, 100] },
          { "t": $op, "s": [172, 172, 100] }
        ] }
      },
      "shapes": [
        $shape,
        $pathShape
        $cutoutPath
        { "ty": "st", "c": { "a": 0, "k": "$color" }, "o": { "a": 0, "k": 100 }, "w": { "a": 0, "k": 9 }, "lc": 2, "lj": 2, "nm": "scene_stroke" },
        { "ty": "st", "c": { "a": 0, "k": "#0A0A0A" }, "o": { "a": 0, "k": 100 }, "w": { "a": 0, "k": 5 }, "lc": 2, "lj": 2, "nm": "cutout_stroke" },
        { "ty": "tr", "p": { "a": 0, "k": [0, 0] }, "a": { "a": 0, "k": [0, 0] }, "s": { "a": 0, "k": [100, 100] }, "r": { "a": 0, "k": 0 }, "o": { "a": 0, "k": 100 } }
      ],
      "ip": 0,
      "op": $op,
      "st": 0,
      "bm": 0
    }
"@
}

function Get-AccentLayerJson([string]$style, [int]$op, [int]$amp, [string]$color, [hashtable]$signature) {
    $half = [int]($op / 2)
  $trail = $signature.accentLen
    return @"
    {
      "ddd": 0,
      "ind": 3,
      "ty": 4,
      "nm": "accent_$style",
      "ks": {
        "o": { "a": 1, "k": [
          { "t": 0, "s": [0] },
          { "t": 8, "s": [72] },
          { "t": $op, "s": [0] }
        ] },
        "r": { "a": 1, "k": [
          { "t": 0, "s": [0] },
          { "t": $half, "s": [$($signature.spinA)] },
          { "t": $op, "s": [$($signature.spinB)] }
        ] },
        "p": { "a": 0, "k": [540, 540, 0] },
        "a": { "a": 0, "k": [0, 0, 0] },
        "s": { "a": 1, "k": [
          { "t": 0, "s": [30, 30, 100] },
          { "t": $half, "s": [100, 100, 100] },
          { "t": $op, "s": [145, 145, 100] }
        ] }
      },
      "shapes": [
        { "ty": "rc", "p": { "a": 0, "k": [0, 0] }, "s": { "a": 0, "k": [$trail, $($signature.accentThick)] }, "r": { "a": 0, "k": 8 }, "nm": "accent_slash" },
        { "ty": "st", "c": { "a": 0, "k": "$color" }, "o": { "a": 0, "k": 100 }, "w": { "a": 0, "k": 6 }, "lc": 2, "lj": 2, "nm": "accent_stroke" },
        { "ty": "tr", "p": { "a": 0, "k": [0, 0] }, "a": { "a": 0, "k": [0, 0] }, "s": { "a": 0, "k": [100, 100] }, "r": { "a": 0, "k": 0 }, "o": { "a": 0, "k": 100 } }
      ],
      "ip": 0,
      "op": $op,
      "st": 0,
      "bm": 0
    }
"@
}

$template = @'
{
  "v": "5.9.6",
  "fr": 60,
  "ip": 0,
  "op": __OP__,
  "w": 1080,
  "h": 1080,
  "nm": "Masken-App___NAME_____STYLE__",
  "ddd": 0,
  "assets": [],
  "layers": [
    {
      "ddd": 0,
      "ind": 1,
      "ty": 4,
      "nm": "core___STYLE__",
      "ks": {
        "o": { "a": 0, "k": 100 },
        "r": { "a": 1, "k": [
          { "t": 0, "s": [0] },
          { "t": __HALF__, "s": [__ROTA__] },
          { "t": __OP__, "s": [__ROTB__] }
        ] },
        "p": { "a": 0, "k": [540, 540, 0] },
        "a": { "a": 0, "k": [0, 0, 0] },
        "s": { "a": 1, "k": [
          { "t": 0, "s": [25, 25, 100] },
          { "t": __HALF__, "s": [100, 100, 100] },
          { "t": __OP__, "s": [160, 160, 100] }
        ] }
      },
      "shapes": [
__SHAPE__
        { "ty": "st", "c": { "a": 0, "k": "__C1__" }, "o": { "a": 0, "k": 100 }, "w": { "a": 0, "k": 16 }, "lc": 2, "lj": 2, "nm": "stroke_main" },
        { "ty": "tr", "p": { "a": 0, "k": [0, 0] }, "a": { "a": 0, "k": [0, 0] }, "s": { "a": 0, "k": [100, 100] }, "r": { "a": 0, "k": 0 }, "o": { "a": 1, "k": [
          { "t": 0, "s": [100] },
          { "t": __OP__, "s": [0] }
        ] } }
      ],
      "ip": 0,
      "op": __OP__,
      "st": 0,
      "bm": 0
    },
__SCENE_LAYER__,
__ACCENT_LAYER__
  ]
}
'@

foreach ($g in $gifts) {
    $half = [int]($g.op / 2)
    $size = 180 + [int]($g.amp * 1.5)
    $ring = [int]($size * 1.45)
    $rotA = 20 + [int]($g.amp / 2)
    $rotB = -35 - [int]($g.amp / 3)
    $shape = Get-ShapeJson -shape $g.shape -size $size
    $signature = Get-GiftSignature -id $g.id
    $sceneLayer = Get-SceneLayerJson -id $g.id -style $g.style -op $g.op -size $ring -color $g.c2 -signature $signature
    $accentLayer = Get-AccentLayerJson -style $g.style -op $g.op -amp $g.amp -color $g.c1 -signature $signature

    $json = $template
    $json = $json.Replace('__OP__', [string]$g.op)
    $json = $json.Replace('__NAME__', $g.name)
    $json = $json.Replace('__STYLE__', $g.style)
    $json = $json.Replace('__HALF__', [string]$half)
    $json = $json.Replace('__ROTA__', [string]$rotA)
    $json = $json.Replace('__ROTB__', [string]$rotB)
    $json = $json.Replace('__C1__', $g.c1)
    $json = $json.Replace('__C2__', $g.c2)
    $json = $json.Replace('__RING__', [string]$ring)
    $json = $json.Replace('__SHAPE__', $shape)
    $json = $json.Replace('__SCENE_LAYER__', $sceneLayer.Trim())
    $json = $json.Replace('__ACCENT_LAYER__', $accentLayer.Trim())

    Set-Content -Path (Join-Path $lottiePath ("$($g.id).json")) -Value $json -NoNewline -Encoding UTF8
}
