import urllib.request
import json
import os

items = {
    "img_cold_coffee.jpg": "Iced_coffee",
    "img_fruit_juice.jpg": "Juice",
    "img_masala_tea.jpg": "Masala_chai",
    "img_veg_burger.jpg": "Veggie_burger",
    "img_french_fries.jpg": "French_fries",
    "img_veg_pizza.jpg": "Pizza",
    "img_paneer_tikka.jpg": "Paneer_tikka",
    "img_chole_bhature.jpg": "Chole_bhature",
    "img_dal_makhani.jpg": "Dal_makhani",
    "img_masala_dosa.jpg": "Masala_dosa",
    "img_idli_sambhar.jpg": "Idli",
    "img_vada.jpg": "Medu_vada",
    "img_samosa.jpg": "Samosa",
    "img_bhel_puri.jpg": "Bhelpuri",
    "img_pani_puri.jpg": "Panipuri"
}

os.makedirs("app/src/main/res/drawable", exist_ok=True)

for filename, title in items.items():
    url = f"https://en.wikipedia.org/w/api.php?action=query&titles={title}&prop=pageimages&format=json&pithumbsize=600"
    try:
        req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36'})
        with urllib.request.urlopen(req) as response:
            data = json.loads(response.read().decode())
            pages = data['query']['pages']
            page_id = list(pages.keys())[0]
            if 'thumbnail' in pages[page_id]:
                img_url = pages[page_id]['thumbnail']['source']
                print(f"Downloading {title} -> {img_url}")
                
                # Download using urllib request with headers
                img_req = urllib.request.Request(img_url, headers={'User-Agent': 'Mozilla/5.0'})
                with urllib.request.urlopen(img_req) as img_resp, open(f"app/src/main/res/drawable/{filename}", 'wb') as out_file:
                    out_file.write(img_resp.read())
            else:
                print(f"No image found for {title}")
    except Exception as e:
        print(f"Failed {title}: {e}")
