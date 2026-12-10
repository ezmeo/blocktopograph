"""python script generating Minecraft BE entity list from Wiki.
"""
from bs4 import BeautifulSoup as Soup
from base64 import b64encode, b64decode
from io import BytesIO
from PIL import Image, ImageDraw
import re
import requests as req
import json
import numpy as np

Wiki_html = "./wikisrc/entities.html"
Sav = "./build/entitieswiki.json"
Sprite_sheet = "./build/entity_sprite_sheet.png"
Entities_json = "./build/entities.json"
Url_host = "https://zh.minecraft.wiki"

def parse_id(tag):
    for ch in tag.contents:
        if isinstance(ch, str):
            try:
                val = int(ch.strip())
            except ValueError:
                val = None
            return val
        else:
            val = parse_id(ch)
            if val is not None:
                return val
    return None


def parse_name(tag):
    name = ''
    for ch in tag.contents:
        if isinstance(ch, str):
            name += ch
        elif ch.name == 'sup':
            continue
        else:
            name += parse_name(ch)
    return name


def parse_list():
    """Copy & Paste the tables containing Bedrock version blocks
        from wiki into a text file then parse it using this function.
    """
    List = []
    doc = Soup(open(Wiki_html).read(), features="lxml")
    cnt = 0
    for row in doc.select('tbody>tr'):
        cols = row.select('td')
        if len(cols) > 4:
            entry = {}
            cnt += 1
            # 1. icon
            imgs = cols[0].select('img')
            if len(imgs) > 1:
                raise RuntimeError()
            elif len(imgs) == 1:
                for img in imgs:
                    entry['icon_src'] = img.attrs['src']
                    # input(entry['icon'])
                    break
            else:
                entry['icon_src'] = '[]'
            # 2. id and its color
            entry['id'] = parse_id(cols[1])
            # 3. identifier
            entry['identifier'] = cols[3].text.strip()
            # 4. page links
            if '（未使用）' not in cols[4].text and cols[4].select('td>a') :
                url = cols[4].select('td>a')[0].attrs['href']
                if '#' in url:
                    url = url[0: url.index('#')]
                entry['page'] = url
            else:
                entry['page'] = '[]'
                entry['stub'] = True
            # 5. name
            entry['name'] = re.sub(r'\([^)]*\)', '',
                                   re.sub(r'[\r\n]', '', parse_name(cols[4]).strip()))
            List.append(entry)
    open(Sav, 'w').write(json.dumps(List))
    print(f"Retrieved {cnt} entities.")
    # for i in range(477):
    #     found = False
    #     for entry in List:
    #         if entry['id'] == i:
    #             found = True
    #             break
    #     if not found:
    #         input(i)


def upgrade_list_get_icons():
    """Get icons according to their url and store in base64 format within the list."""
    List = json.loads(open(Sav).read())
    for entity in List:
        if entity.get('icon') is None:
            src = entity.get('icon_src')
            if src is None:
                input(f"empty {entity['identifier']}")
            elif entity.get("stub") is None:
                try:
                    entity['icon'] = b64encode(
                        req.get(Url_host+src).content).decode('ascii')
                except:
                    input(f"error retrieving icon for {entity['identifier']}")
    open(Sav, 'w').write(json.dumps(List, indent=4))


def update_list_generate_icons():
    """Generate tile png for all icons and store x and y offsets for icons."""
    List = json.loads(open(Sav).read())
    icons_cnt = 0
    cols_cnt = 16
    size_per_icon = 16
    width = size_per_icon * cols_cnt
    for entity in List:
        if entity.get('icon') is not None:
            icons_cnt += 1
    height = size_per_icon * ((icons_cnt - 1) // cols_cnt + 1)
    icons = Image.new('RGBA', (width, height))
    x = y = 0
    for entity in List:
        icon = entity.get('icon')
        if icon is None:
            continue
        icon = Image.open(BytesIO(b64decode(icon.encode('ascii'))))
        if icon.width != size_per_icon or icon.height != size_per_icon:
            # input(f"{block['identifier']}:{icon.width}x{icon.height}")
            pass
        if icon.mode != 'RGBA':
            icon = icon.convert('RGBA')
        icons.paste(icon, (x, y))
        arr = np.array(icon)
        entity['icon_x'], entity['icon_y'] = x, y
        x += size_per_icon
        if x >= width:
            x = 0
            y += size_per_icon
    unknown_icon = Image.open(BytesIO(b64decode('iVBORw0KGgoAAAANSUhEUgAAABAAAAAQAgMAAABinRfyAAAADFBMVEVaWlqdnZ3c3Nz///+TB2tQAAAARElEQVR4XkWLsQkAIAwEs4wWjmBjb22WcBDBFawsRCQT2mkiAa84joeHRzhngycaqu5YNbJmkc2yVpPKUqT1HwYxgXABoBQcZro1tk4AAAAASUVORK5CYII=')))
    icons.paste(unknown_icon, (x, y))
    icons.save(Sprite_sheet)
    unknown_entry = {}
    unknown_entry["id"] = 999
    unknown_entry["identifier"] = "unknown"
    unknown_entry["name"] = "\u672a\u77e5"
    unknown_entry["icon_x"] = x
    unknown_entry["icon_y"] = y
    List.append(unknown_entry)
    open(Sav, 'w').write(json.dumps(List, indent=4))


def generate_entities_enum():
    List = json.loads(open(Sav).read())
    cnt = 1
    with open('./build/entities.txt', 'w') as hole:
        for i in range(len(List)):
            entity = List[i]
            if entity.get("stub") is not None:
                #hole.write('//')
                continue
            hole.write(
                f'{entity["identifier"].upper()}('
            )
            hole.write(
                f'{entity.get("id",-1)}, ')
            hole.write(f'"{entity.get("name","<Unknown>")}", ')
            hole.write(f'new String[]{{"{str.capitalize(entity["identifier"])}", "{entity["identifier"]}", "{entity["name"]}"}}, ')
            hole.write(f'"{entity["identifier"]}", {cnt})')
            cnt += 1
            hole.write(';'if i == len(List) - 1 else',')
            hole.write('\n')
            
    with open('./build/strings_entities_zh.xml', 'w') as xml_cn:
        for i in range(len(List)):
            entity = List[i]
            if entity.get("stub") is not None:
                continue
            xml_cn.write(
                f'<string name="entity_{entity["identifier"]}">{entity.get("name","未知")}</string>')
            xml_cn.write('\n')
            
    with open('./build/strings_entities_en.xml', 'w') as xml_en:
        for i in range(len(List)):
            entity = List[i]
            if entity.get("stub") is not None:
                continue
            xml_en.write(
                f'<string name="entity_{entity["identifier"]}">{ str.title( str.replace(entity.get("identifier","unknown"), '_', ' ') ) }</string>')
            xml_en.write('\n')

def generate_entities_json():
    List = json.loads(open(Sav).read())
    Entities = []
    for entity in List:
        entry = {}
        entry['id'] = f'minecraft:{entity["identifier"]}'
        entry['legacy_id'] = entity.get("id",-1)
        entry['sprite_x'] = entity.get("icon_x",-1)
        entry['sprite_y'] = entity.get("icon_y",-1)
        
        
        
        Entities.append(entry)
    open(Entities_json, 'w').write(json.dumps(Entities))

def __main__():
    parse_list()
    upgrade_list_get_icons()
    input("...")
    update_list_generate_icons()
    generate_entities_enum()
    #generate_entities_json()

if __name__ == '__main__':
    __main__()
