"""
freeform_parser.py — Intelligent Natural Language 24-Hour Dietary Recall Parser.

Enables rural mothers and frontline ASHA workers to enter their daily food intake
freely in their own words (English, Hindi, or Hinglish) without being restricted
to a pre-selected dropdown or fixed items.

Parses everyday Indian foods, household portion counts (rotis, katoris, cups, glasses),
and maps them to authoritative ICMR-NIN Indian Food Composition Tables (IFCT 2017).
"""
import re
from typing import Dict, Any, List, Tuple, Optional
from pydantic import BaseModel, Field


class ParsedFoodItem(BaseModel):
    raw_text: str
    matched_food: str
    food_name_en: str
    food_name_hi: str
    icon: str
    quantity: float
    unit: str
    energy_kcal: float
    protein_g: float
    carbohydrates_g: float
    fat_g: float
    iron_mg: float
    calcium_mg: float
    folate_mcg: float


class MealBlocksInput(BaseModel):
    breakfast: Optional[str] = Field(None, description="Foods eaten during breakfast / सुबह का नाश्ता")
    lunch: Optional[str] = Field(None, description="Foods eaten during lunch / दोपहर का खाना")
    dinner: Optional[str] = Field(None, description="Foods eaten during dinner / रात का खाना")
    others: Optional[str] = Field(None, description="Foods eaten during snacks, tea or others / शाम का नाश्ता या अन्य")


class DietTextParseResult(BaseModel):
    raw_input_text: str
    items_detected: List[ParsedFoodItem]
    total_energy_kcal: float
    total_protein_g: float
    total_carbohydrates_g: float
    total_fat_g: float
    total_iron_mg: float
    total_calcium_mg: float
    total_folate_mcg: float
    food_summary: List[str]
    unrecognized_segments: List[str] = []
    meal_blocks: Optional[MealBlocksInput] = None


# ── COMPREHENSIVE INDIAN FOOD DATABASE (ICMR-NIN IFCT 2017) ─────────────────
# Standard portion nutrient content
FOOD_KNOWLEDGE_BASE: List[Dict[str, Any]] = [
    # ── Cereals, Grains & Breads ───────────────────────────
    {
        "id": "wheat_roti",
        "name_en": "Wheat Roti / Chapati",
        "name_hi": "गेहूं की रोटी / चपाती",
        "icon": "🫓",
        "standard_unit": "roti",
        "keywords": [
            "roti", "rotis", "chapati", "chapatis", "phulka", "fulka", "phulki", "fulki",
            "phulke", "rotli", "rotlo", "rotiya", "chapathi", "chapathis", "chapatlu",
            "poli", "tandoori roti", "रोटी", "चपाती", "फुल्का", "फुलकी", "रोटली", "पोळी"
        ],
        "nutrients_per_unit": {
            "energy_kcal": 85.0, "protein_g": 3.0, "carbohydrates_g": 17.5, "fat_g": 0.4,
            "fibre_g": 2.7, "iron_mg": 1.2, "calcium_mg": 12.0, "folate_mcg": 15.0
        }
    },
    {
        "id": "paratha",
        "name_en": "Paratha (Plain/Stuffed)",
        "name_hi": "पराठा (सादा / आलू / गोभी)",
        "icon": "🫓",
        "standard_unit": "paratha",
        "keywords": ["paratha", "parathas", "parantha", "paranthas", "parathe", "paranthe", "aloo paratha", "gobi paratha", "mooli paratha", "paneer paratha", "पराठा", "परांठे"],
        "nutrients_per_unit": {
            "energy_kcal": 180.0, "protein_g": 4.2, "carbohydrates_g": 24.0, "fat_g": 7.8,
            "fibre_g": 2.5, "iron_mg": 1.5, "calcium_mg": 20.0, "folate_mcg": 18.0
        }
    },
    {
        "id": "puri",
        "name_en": "Puri / Poori",
        "name_hi": "पूरी",
        "icon": "🫓",
        "standard_unit": "puri",
        "keywords": ["puri", "puris", "poori", "pooris", "पूरी", "पूरियां"],
        "nutrients_per_unit": {
            "energy_kcal": 110.0, "protein_g": 2.1, "carbohydrates_g": 13.5, "fat_g": 5.8,
            "fibre_g": 1.2, "iron_mg": 0.8, "calcium_mg": 10.0, "folate_mcg": 10.0
        }
    },
    {
        "id": "cooked_rice",
        "name_en": "Cooked Rice",
        "name_hi": "चावल / भात",
        "icon": "🍚",
        "standard_unit": "katori",
        "keywords": [
            "rice", "chawal", "bhaat", "bhat", "annam", "saadam", "sadham",
            "cooked rice", "boiled rice", "white rice", "brown rice", "jeera rice",
            "चावल", "भात", "अन्नम"
        ],
        "nutrients_per_unit": {
            "energy_kcal": 170.0, "protein_g": 3.2, "carbohydrates_g": 38.0, "fat_g": 0.4,
            "fibre_g": 0.8, "iron_mg": 0.6, "calcium_mg": 10.0, "folate_mcg": 8.0
        }
    },
    {
        "id": "khichdi",
        "name_en": "Khichdi",
        "name_hi": "दाल-चावल खिचड़ी",
        "icon": "🍲",
        "standard_unit": "bowl",
        "keywords": ["khichdi", "khichri", "khichadi", "pongal", "खिचड़ी", "पोंगल"],
        "nutrients_per_unit": {
            "energy_kcal": 195.0, "protein_g": 6.8, "carbohydrates_g": 34.0, "fat_g": 3.5,
            "fibre_g": 3.2, "iron_mg": 2.2, "calcium_mg": 30.0, "folate_mcg": 35.0
        }
    },
    {
        "id": "poha",
        "name_en": "Poha / Beaten Rice",
        "name_hi": "पोहा / चिवड़ा",
        "icon": "🥣",
        "standard_unit": "plate",
        "keywords": ["poha", "pohe", "chivda", "aval", "atukulu", "पोहा"],
        "nutrients_per_unit": {
            "energy_kcal": 180.0, "protein_g": 3.5, "carbohydrates_g": 32.0, "fat_g": 4.5,
            "fibre_g": 2.2, "iron_mg": 3.2, "calcium_mg": 25.0, "folate_mcg": 20.0
        }
    },
    {
        "id": "upma",
        "name_en": "Upma / Suji",
        "name_hi": "उपमा / सूजी",
        "icon": "🥣",
        "standard_unit": "plate",
        "keywords": ["upma", "uppittu", "suji upma", "rava upma", "उपमा"],
        "nutrients_per_unit": {
            "energy_kcal": 190.0, "protein_g": 4.5, "carbohydrates_g": 33.0, "fat_g": 4.8,
            "fibre_g": 1.8, "iron_mg": 1.4, "calcium_mg": 20.0, "folate_mcg": 18.0
        }
    },
    {
        "id": "idli",
        "name_en": "Idli",
        "name_hi": "इडली",
        "icon": "⚪",
        "standard_unit": "piece",
        "keywords": ["idli", "idlis", "idly", "इडली"],
        "nutrients_per_unit": {
            "energy_kcal": 65.0, "protein_g": 2.2, "carbohydrates_g": 13.0, "fat_g": 0.2,
            "fibre_g": 0.8, "iron_mg": 0.5, "calcium_mg": 14.0, "folate_mcg": 12.0
        }
    },
    {
        "id": "dosa",
        "name_en": "Dosa / Plain Dosa",
        "name_hi": "डोसा",
        "icon": "🥞",
        "standard_unit": "piece",
        "keywords": ["dosa", "dosas", "dose", "masala dosa", "plain dosa", "डोसा"],
        "nutrients_per_unit": {
            "energy_kcal": 145.0, "protein_g": 3.8, "carbohydrates_g": 22.0, "fat_g": 4.5,
            "fibre_g": 1.4, "iron_mg": 1.1, "calcium_mg": 22.0, "folate_mcg": 20.0
        }
    },
    {
        "id": "bread",
        "name_en": "Bread Slice",
        "name_hi": "ब्रेड",
        "icon": "🍞",
        "standard_unit": "slice",
        "keywords": ["bread", "breads", "toast", "sandwich", "ब्रेड"],
        "nutrients_per_unit": {
            "energy_kcal": 75.0, "protein_g": 2.5, "carbohydrates_g": 14.0, "fat_g": 0.8,
            "fibre_g": 1.0, "iron_mg": 0.7, "calcium_mg": 18.0, "folate_mcg": 15.0
        }
    },
    {
        "id": "sattu",
        "name_en": "Sattu / Sattu Drink",
        "name_hi": "सत्तू (चना)",
        "icon": "🥤",
        "standard_unit": "glass",
        "keywords": ["sattu", "satu", "sattu drink", "sattu sharbat", "सत्तू"],
        "nutrients_per_unit": {
            "energy_kcal": 165.0, "protein_g": 9.5, "carbohydrates_g": 24.0, "fat_g": 2.5,
            "fibre_g": 4.2, "iron_mg": 3.8, "calcium_mg": 45.0, "folate_mcg": 40.0
        }
    },
    {
        "id": "dalia",
        "name_en": "Dalia / Cracked Wheat Porridge",
        "name_hi": "दलिया",
        "icon": "🥣",
        "standard_unit": "bowl",
        "keywords": ["dalia", "daliya", "broken wheat", "porridge", "दलिया"],
        "nutrients_per_unit": {
            "energy_kcal": 150.0, "protein_g": 4.8, "carbohydrates_g": 28.0, "fat_g": 1.8,
            "fibre_g": 4.0, "iron_mg": 2.2, "calcium_mg": 24.0, "folate_mcg": 25.0
        }
    },
    {
        "id": "millet_roti",
        "name_en": "Millet Roti (Ragi / Bajra / Jowar)",
        "name_hi": "बाजरा / ज्वार / रागी की रोटी",
        "icon": "🫓",
        "standard_unit": "roti",
        "keywords": ["ragi roti", "bajra roti", "jowar roti", "bhakri", "ragi", "bajra", "jowar", "रागी", "बाजरा", "ज्वार", "भाकरी"],
        "nutrients_per_unit": {
            "energy_kcal": 95.0, "protein_g": 3.2, "carbohydrates_g": 19.0, "fat_g": 1.2,
            "fibre_g": 3.8, "iron_mg": 2.5, "calcium_mg": 85.0, "folate_mcg": 22.0
        }
    },

    # ── Pulses, Dals & Legumes ─────────────────────────────
    {
        "id": "cooked_dal",
        "name_en": "Cooked Dal / Pulses",
        "name_hi": "दाल (अरहर / मूँग / मसूर / चना)",
        "icon": "🍲",
        "standard_unit": "katori",
        "keywords": ["dal", "daal", "dhal", "pulses", "lentils", "arhar dal", "toor dal", "moong dal", "masoor dal", "urad dal", "peeli dal", "दाल", "अरहर", "मूँग", "मसूर"],
        "nutrients_per_unit": {
            "energy_kcal": 125.0, "protein_g": 7.2, "carbohydrates_g": 16.5, "fat_g": 3.5,
            "fibre_g": 4.8, "iron_mg": 2.2, "calcium_mg": 38.0, "folate_mcg": 45.0
        }
    },
    {
        "id": "rajma",
        "name_en": "Rajma / Kidney Beans",
        "name_hi": "राजमा",
        "icon": "🍲",
        "standard_unit": "katori",
        "keywords": ["rajma", "rajmah", "kidney beans", "राजमा"],
        "nutrients_per_unit": {
            "energy_kcal": 160.0, "protein_g": 9.2, "carbohydrates_g": 25.0, "fat_g": 3.0,
            "fibre_g": 6.5, "iron_mg": 3.0, "calcium_mg": 52.0, "folate_mcg": 70.0
        }
    },
    {
        "id": "chole",
        "name_en": "Chole / Chickpeas / Chana",
        "name_hi": "छोले / चना",
        "icon": "🍲",
        "standard_unit": "katori",
        "keywords": ["chole", "chhole", "chana", "kabuli chana", "kala chana", "chickpeas", "छोले", "चना", "काला चना"],
        "nutrients_per_unit": {
            "energy_kcal": 170.0, "protein_g": 9.0, "carbohydrates_g": 26.0, "fat_g": 4.0,
            "fibre_g": 6.8, "iron_mg": 3.4, "calcium_mg": 58.0, "folate_mcg": 65.0
        }
    },
    {
        "id": "sambar",
        "name_en": "Sambar / Sambhar",
        "name_hi": "सांभर",
        "icon": "🍲",
        "standard_unit": "katori",
        "keywords": ["sambar", "sambhar", "rasam", "सांभर", "रसम"],
        "nutrients_per_unit": {
            "energy_kcal": 95.0, "protein_g": 4.2, "carbohydrates_g": 14.0, "fat_g": 2.5,
            "fibre_g": 3.2, "iron_mg": 1.6, "calcium_mg": 32.0, "folate_mcg": 30.0
        }
    },
    {
        "id": "sprouts",
        "name_en": "Sprouts / Sprouted Pulses",
        "name_hi": "अंकुरित दाल / चना / मूँग",
        "icon": "🌱",
        "standard_unit": "katori",
        "keywords": ["sprout", "sprouts", "sprouted moong", "sprouted chana", "ankurit", "अंकुरित"],
        "nutrients_per_unit": {
            "energy_kcal": 115.0, "protein_g": 8.5, "carbohydrates_g": 18.0, "fat_g": 1.0,
            "fibre_g": 5.0, "iron_mg": 3.8, "calcium_mg": 48.0, "folate_mcg": 85.0
        }
    },
    {
        "id": "besan_chilla",
        "name_en": "Besan Chilla / Gramflour Pancake",
        "name_hi": "बेसन का चीला",
        "icon": "🥞",
        "standard_unit": "piece",
        "keywords": ["chilla", "cheela", "besan chilla", "besan cheela", "चीला", "बेसन चीला"],
        "nutrients_per_unit": {
            "energy_kcal": 140.0, "protein_g": 7.0, "carbohydrates_g": 18.0, "fat_g": 4.5,
            "fibre_g": 3.5, "iron_mg": 2.0, "calcium_mg": 35.0, "folate_mcg": 40.0
        }
    },

    # ── Vegetables & Leafy Greens (Saag) ───────────────────
    {
        "id": "cooked_sabzi",
        "name_en": "Cooked Sabzi (Mixed/Seasonal)",
        "name_hi": "पकी सब्ज़ी (आलू / गोभी / भिंडी / लौकी)",
        "icon": "🥔",
        "standard_unit": "katori",
        "keywords": ["sabzi", "sabji", "subzi", "subji", "vegetable", "vegetables", "curry", "aloo gobi", "bhindi", "lauki", "tinda", "torai", "baingan", "brinjal", "aloo", "potato", "karela", "ghiya", "सब्ज़ी", "सब्जी", "आलू गोभी", "भिंडी", "लौकी", "बैंगन"],
        "nutrients_per_unit": {
            "energy_kcal": 85.0, "protein_g": 2.0, "carbohydrates_g": 10.5, "fat_g": 4.0,
            "fibre_g": 3.2, "iron_mg": 1.1, "calcium_mg": 32.0, "folate_mcg": 25.0
        }
    },
    {
        "id": "green_leafy_saag",
        "name_en": "Green Leafy Veg / Saag (Spinach/Methi)",
        "name_hi": "हरी पत्तेदार सब्ज़ी (पालक / मेथी / सरसों / बथुआ)",
        "icon": "🥬",
        "standard_unit": "katori",
        "keywords": ["saag", "sag", "palak", "spinach", "methi", "fenugreek", "sarson saag", "bathua", "chaulai", "moringa", "drumstick leaves", "palak paneer", "पालक", "मेथी", "सरसों का साग", "साग", "बथुआ"],
        "nutrients_per_unit": {
            "energy_kcal": 65.0, "protein_g": 3.2, "carbohydrates_g": 6.0, "fat_g": 3.0,
            "fibre_g": 4.5, "iron_mg": 4.2, "calcium_mg": 130.0, "folate_mcg": 85.0
        }
    },
    {
        "id": "salad",
        "name_en": "Fresh Salad (Cucumber / Tomato / Carrot)",
        "name_hi": "कच्चा सलाद (खीरा / टमाटर / गाजर)",
        "icon": "🥗",
        "standard_unit": "plate",
        "keywords": ["salad", "kheera", "cucumber", "tamatar", "tomato", "gajar", "carrot", "kachumber", "सलाद", "खीरा", "गाजर"],
        "nutrients_per_unit": {
            "energy_kcal": 35.0, "protein_g": 1.2, "carbohydrates_g": 7.0, "fat_g": 0.2,
            "fibre_g": 2.5, "iron_mg": 0.8, "calcium_mg": 25.0, "folate_mcg": 28.0
        }
    },

    # ── Dairy ──────────────────────────────────────────────
    {
        "id": "milk",
        "name_en": "Milk",
        "name_hi": "दूध",
        "icon": "🥛",
        "standard_unit": "glass",
        "keywords": ["milk", "doodh", "dudh", "cow milk", "buffalo milk", "दूध"],
        "nutrients_per_unit": {
            "energy_kcal": 135.0, "protein_g": 6.5, "carbohydrates_g": 10.0, "fat_g": 7.5,
            "fibre_g": 0.0, "iron_mg": 0.1, "calcium_mg": 240.0, "folate_mcg": 12.0
        }
    },
    {
        "id": "curd_dahi",
        "name_en": "Curd / Dahi",
        "name_hi": "दही / रायता",
        "icon": "🥣",
        "standard_unit": "katori",
        "keywords": ["curd", "dahi", "yogurt", "raita", "दही", "रायता"],
        "nutrients_per_unit": {
            "energy_kcal": 100.0, "protein_g": 5.2, "carbohydrates_g": 6.5, "fat_g": 6.0,
            "fibre_g": 0.0, "iron_mg": 0.1, "calcium_mg": 190.0, "folate_mcg": 10.0
        }
    },
    {
        "id": "chaas_buttermilk",
        "name_en": "Buttermilk / Chaas",
        "name_hi": "छाछ / मट्ठा",
        "icon": "🥛",
        "standard_unit": "glass",
        "keywords": ["chaas", "chach", "buttermilk", "mattha", "छाछ", "मट्ठा"],
        "nutrients_per_unit": {
            "energy_kcal": 55.0, "protein_g": 3.0, "carbohydrates_g": 4.5, "fat_g": 2.5,
            "fibre_g": 0.0, "iron_mg": 0.1, "calcium_mg": 130.0, "folate_mcg": 8.0
        }
    },
    {
        "id": "paneer",
        "name_en": "Paneer / Cottage Cheese",
        "name_hi": "पनीर",
        "icon": "🧀",
        "standard_unit": "serving",
        "keywords": ["paneer", "cottage cheese", "paneer bhurji", "पनीर"],
        "nutrients_per_unit": {
            "energy_kcal": 145.0, "protein_g": 9.5, "carbohydrates_g": 2.0, "fat_g": 11.0,
            "fibre_g": 0.0, "iron_mg": 0.2, "calcium_mg": 210.0, "folate_mcg": 10.0
        }
    },

    # ── Eggs, Meat & Fish ──────────────────────────────────
    {
        "id": "egg",
        "name_en": "Egg (Boiled / Omelette / Curry)",
        "name_hi": "अंडा (उबला / ऑमलेट / करी)",
        "icon": "🥚",
        "standard_unit": "egg",
        "keywords": ["egg", "eggs", "anda", "ande", "boiled egg", "omelette", "omlet", "egg curry", "अंडा", "अंडे", "ऑमलेट"],
        "nutrients_per_unit": {
            "energy_kcal": 75.0, "protein_g": 6.5, "carbohydrates_g": 0.6, "fat_g": 5.0,
            "fibre_g": 0.0, "iron_mg": 1.0, "calcium_mg": 26.0, "folate_mcg": 22.0
        }
    },
    {
        "id": "chicken",
        "name_en": "Chicken / Poultry Curry",
        "name_hi": "चिकन / मुर्गा करी",
        "icon": "🍗",
        "standard_unit": "serving",
        "keywords": ["chicken", "murga", "poultry", "chicken curry", "चिकन", "मुर्गा"],
        "nutrients_per_unit": {
            "energy_kcal": 175.0, "protein_g": 21.0, "carbohydrates_g": 1.5, "fat_g": 8.5,
            "fibre_g": 0.0, "iron_mg": 1.8, "calcium_mg": 20.0, "folate_mcg": 12.0
        }
    },
    {
        "id": "fish",
        "name_en": "Fish / Fish Curry",
        "name_hi": "मछली / मछली करी",
        "icon": "🐟",
        "standard_unit": "serving",
        "keywords": ["fish", "machli", "machhli", "fish curry", "fried fish", "मछली"],
        "nutrients_per_unit": {
            "energy_kcal": 140.0, "protein_g": 18.0, "carbohydrates_g": 0.5, "fat_g": 6.5,
            "fibre_g": 0.0, "iron_mg": 2.0, "calcium_mg": 45.0, "folate_mcg": 15.0
        }
    },
    {
        "id": "mutton",
        "name_en": "Mutton / Meat",
        "name_hi": "मीट / मटन / गोश्त",
        "icon": "🥩",
        "standard_unit": "serving",
        "keywords": ["mutton", "meat", "gosht", "lamb", "goat meat", "मटन", "गोश्त", "मीट"],
        "nutrients_per_unit": {
            "energy_kcal": 210.0, "protein_g": 20.0, "carbohydrates_g": 0.0, "fat_g": 14.0,
            "fibre_g": 0.0, "iron_mg": 2.8, "calcium_mg": 22.0, "folate_mcg": 10.0
        }
    },

    # ── Fruits, Nuts & Jaggery ─────────────────────────────
    {
        "id": "fruits",
        "name_en": "Fresh Seasonal Fruit (Banana/Apple/Guava)",
        "name_hi": "ताज़ा फल (केला / सेब / अमरूद / संतरा / पपीता)",
        "icon": "🍎",
        "standard_unit": "fruit",
        "keywords": ["fruit", "fruits", "banana", "kela", "apple", "seb", "guava", "amrood", "orange", "santra", "mango", "aam", "papaya", "papita", "pomegranate", "anar", "फल", "केला", "सेब", "अमरूद", "संतरा", "आम", "पपीता", "अनार"],
        "nutrients_per_unit": {
            "energy_kcal": 70.0, "protein_g": 1.1, "carbohydrates_g": 16.5, "fat_g": 0.2,
            "fibre_g": 2.6, "iron_mg": 0.5, "calcium_mg": 18.0, "folate_mcg": 22.0
        }
    },
    {
        "id": "jaggery",
        "name_en": "Jaggery / Gud",
        "name_hi": "गुड़",
        "icon": "🍯",
        "standard_unit": "piece",
        "keywords": ["jaggery", "gud", "gur", "गुड़"],
        "nutrients_per_unit": {
            "energy_kcal": 55.0, "protein_g": 0.2, "carbohydrates_g": 14.0, "fat_g": 0.0,
            "fibre_g": 0.0, "iron_mg": 1.8, "calcium_mg": 12.0, "folate_mcg": 2.0
        }
    },
    {
        "id": "peanuts_nuts",
        "name_en": "Peanuts / Almonds / Nuts",
        "name_hi": "मूंगफली / बादाम / मेवे",
        "icon": "🥜",
        "standard_unit": "handful",
        "keywords": ["peanut", "peanuts", "moongphali", "mungfali", "almond", "almonds", "badam", "nuts", "cashew", "kaju", "मूंगफली", "बादाम", "मेवे"],
        "nutrients_per_unit": {
            "energy_kcal": 160.0, "protein_g": 6.8, "carbohydrates_g": 6.0, "fat_g": 13.5,
            "fibre_g": 2.5, "iron_mg": 1.4, "calcium_mg": 35.0, "folate_mcg": 35.0
        }
    },

    # ── Beverages, Snacks & Fats ───────────────────────────
    {
        "id": "tea_chai",
        "name_en": "Tea / Chai",
        "name_hi": "चाय",
        "icon": "☕",
        "standard_unit": "cup",
        "keywords": ["tea", "chai", "cha", "चाय"],
        "nutrients_per_unit": {
            "energy_kcal": 45.0, "protein_g": 1.5, "carbohydrates_g": 6.5, "fat_g": 1.5,
            "fibre_g": 0.0, "iron_mg": 0.1, "calcium_mg": 45.0, "folate_mcg": 4.0
        }
    },
    {
        "id": "biscuit",
        "name_en": "Biscuits / Cookies",
        "name_hi": "बिस्कुट",
        "icon": "🍪",
        "standard_unit": "pieces",
        "keywords": ["biscuit", "biscuits", "cookie", "cookies", "बिस्कुट"],
        "nutrients_per_unit": {
            "energy_kcal": 80.0, "protein_g": 1.2, "carbohydrates_g": 12.5, "fat_g": 3.0,
            "fibre_g": 0.3, "iron_mg": 0.4, "calcium_mg": 10.0, "folate_mcg": 5.0
        }
    },
    {
        "id": "oil_ghee",
        "name_en": "Cooking Oil / Ghee",
        "name_hi": "तेल / घी",
        "icon": "🥄",
        "standard_unit": "tsp",
        "keywords": ["oil", "ghee", "butter", "makhan", "mustard oil", "tel", "तेल", "घी", "मक्खन"],
        "nutrients_per_unit": {
            "energy_kcal": 45.0, "protein_g": 0.0, "carbohydrates_g": 0.0, "fat_g": 5.0,
            "fibre_g": 0.0, "iron_mg": 0.0, "calcium_mg": 0.0, "folate_mcg": 0.0
        }
    },
    {
        "id": "samosa_snack",
        "name_en": "Samosa / Pakora / Snack",
        "name_hi": "समोसा / पकौड़ा / नमकीन",
        "icon": "🥟",
        "standard_unit": "piece",
        "keywords": ["samosa", "samosas", "pakora", "pakoda", "kachori", "namkeen", "समोसा", "पकौड़ा", "कचौड़ी"],
        "nutrients_per_unit": {
            "energy_kcal": 210.0, "protein_g": 3.8, "carbohydrates_g": 24.0, "fat_g": 11.5,
            "fibre_g": 1.5, "iron_mg": 1.0, "calcium_mg": 15.0, "folate_mcg": 12.0
        }
    }
]

# Word-to-number mapping (English + Hindi/Hinglish)
NUMBER_WORDS: Dict[str, float] = {
    "one": 1.0, "two": 2.0, "three": 3.0, "four": 4.0, "five": 5.0,
    "six": 6.0, "seven": 7.0, "eight": 8.0, "nine": 9.0, "ten": 10.0,
    "a": 1.0, "an": 1.0, "half": 0.5, "quarter": 0.25,
    "ek": 1.0, "do": 2.0, "teen": 3.0, "char": 4.0, "chaar": 4.0, "paanch": 5.0, "panch": 5.0,
    "chhah": 6.0, "che": 6.0, "saat": 7.0, "aath": 8.0, "nau": 9.0, "dus": 10.0,
    "aadha": 0.5, "adha": 0.5, "derh": 1.5, "dhai": 2.5, "thoda": 0.5, "thodi": 0.5,
    "एक": 1.0, "दो": 2.0, "तीन": 3.0, "चार": 4.0, "पांच": 5.0,
    "छह": 6.0, "सात": 7.0, "आठ": 8.0, "नौ": 9.0, "दस": 10.0,
    "आधा": 0.5, "डेढ़": 1.5, "ढाई": 2.5
}


def _extract_quantity_from_phrase(phrase: str) -> Tuple[float, str]:
    """
    Extracts number/quantity from a phrase segment.
    e.g. '3 rotis' -> (3.0, 'rotis')
         'two katoris dal' -> (2.0, 'katoris dal')
         'half glass milk' -> (0.5, 'glass milk')
    """
    cleaned = phrase.strip()
    
    # 1. Match numeric digits (e.g. 1.5, 2, 1/2)
    digit_match = re.search(r'\b(\d+(?:\.\d+)?|\d+/\d+)\b', cleaned)
    if digit_match:
        val_str = digit_match.group(1)
        if '/' in val_str:
            num, denom = val_str.split('/')
            qty = float(num) / float(denom) if float(denom) != 0 else 1.0
        else:
            qty = float(val_str)
        # Remove digit from remainder to prevent re-matching
        remainder = cleaned[:digit_match.start()] + cleaned[digit_match.end():]
        return max(qty, 0.25), remainder.strip()

    # 2. Match word numbers (e.g. 'two', 'ek', 'half', 'aadha')
    words = cleaned.lower().split()
    for w in words:
        if w in NUMBER_WORDS:
            qty = NUMBER_WORDS[w]
            remainder = re.sub(rf'\b{re.escape(w)}\b', '', cleaned, flags=re.IGNORECASE)
            return qty, remainder.strip()

    # Default to 1 portion if no explicit number mentioned
    return 1.0, cleaned


def parse_freeform_diet_text(diet_text: str) -> DietTextParseResult:
    """
    Parses a freeform 24-hour dietary intake recall paragraph into detected foods,
    portions, and calculates total macro and micronutrient totals according to ICMR-NIN IFCT.
    """
    if not diet_text or not diet_text.strip():
        return DietTextParseResult(
            raw_input_text="",
            items_detected=[],
            total_energy_kcal=0.0,
            total_protein_g=0.0,
            total_carbohydrates_g=0.0,
            total_fat_g=0.0,
            total_iron_mg=0.0,
            total_calcium_mg=0.0,
            total_folate_mcg=0.0,
            food_summary=[]
        )

    # 1. Normalize and split text by lines, punctuation, meal indicators, and conjunctions
    norm_text = diet_text.replace("\r\n", "\n").replace("\r", "\n")
    
    # Replace common meal section headers with commas
    norm_text = re.sub(
        r'(?i)\b(breakfast|lunch|dinner|snack|morning|afternoon|evening|night|subah|dopahar|shaam|raat)\s*[:\-–]',
        ',',
        norm_text
    )

    # Split delimiters: newline, comma, semicolon, period, and common conjunctions
    delimiters = r'[\n,;.]|\band\b|\baur\b|\bwith\b|\bke saath\b|\bऔर\b|\bतथा\b|\+|\&'
    phrases = [p.strip() for p in re.split(delimiters, norm_text, flags=re.IGNORECASE) if p.strip()]

    detected_items: List[ParsedFoodItem] = []
    unrecognized_list: List[str] = []

    # Track already matched words to avoid double-counting overlapping foods
    for phrase in phrases:
        phrase_lower = phrase.lower()
        if len(phrase_lower) < 2:
            continue

        matched_food_def = None
        longest_match_len = 0

        # Find best matching food item in knowledge base
        for food_entry in FOOD_KNOWLEDGE_BASE:
            for kw in food_entry["keywords"]:
                pattern = rf'\b{re.escape(kw.lower())}\b'
                if re.search(pattern, phrase_lower):
                    if len(kw) > longest_match_len:
                        matched_food_def = food_entry
                        longest_match_len = len(kw)

        if matched_food_def:
            qty, _ = _extract_quantity_from_phrase(phrase)
            nutr = matched_food_def["nutrients_per_unit"]
            
            item = ParsedFoodItem(
                raw_text=phrase,
                matched_food=matched_food_def["id"],
                food_name_en=matched_food_def["name_en"],
                food_name_hi=matched_food_def["name_hi"],
                icon=matched_food_def["icon"],
                quantity=qty,
                unit=matched_food_def["standard_unit"],
                energy_kcal=round(nutr["energy_kcal"] * qty, 1),
                protein_g=round(nutr["protein_g"] * qty, 1),
                carbohydrates_g=round(nutr["carbohydrates_g"] * qty, 1),
                fat_g=round(nutr["fat_g"] * qty, 1),
                iron_mg=round(nutr["iron_mg"] * qty, 2),
                calcium_mg=round(nutr["calcium_mg"] * qty, 1),
                folate_mcg=round(nutr["folate_mcg"] * qty, 1)
            )
            detected_items.append(item)
        else:
            # Check if this phrase had meaningful words
            clean_word = re.sub(r'[^a-zA-Z\u0900-\u097F\s]', '', phrase).strip()
            if len(clean_word) > 2 and clean_word.lower() not in ("for", "in", "me", "ko", "ne", "ate", "had", "drank", "khaya", "piya"):
                unrecognized_list.append(clean_word)

    # 2. Compute grand totals
    total_energy = round(sum(i.energy_kcal for i in detected_items), 1)
    total_protein = round(sum(i.protein_g for i in detected_items), 1)
    total_carbs = round(sum(i.carbohydrates_g for i in detected_items), 1)
    total_fat = round(sum(i.fat_g for i in detected_items), 1)
    total_iron = round(sum(i.iron_mg for i in detected_items), 2)
    total_calcium = round(sum(i.calcium_mg for i in detected_items), 1)
    total_folate = round(sum(i.folate_mcg for i in detected_items), 1)

    # 3. Create food summary strings
    summary = []
    for item in detected_items:
        q_str = f"{int(item.quantity)}" if item.quantity == int(item.quantity) else f"{item.quantity:.1f}"
        summary.append(f"{item.icon} {q_str} {item.unit} {item.food_name_en} ({item.food_name_hi})")

    return DietTextParseResult(
        raw_input_text=diet_text,
        items_detected=detected_items,
        total_energy_kcal=total_energy,
        total_protein_g=total_protein,
        total_carbohydrates_g=total_carbs,
        total_fat_g=total_fat,
        total_iron_mg=total_iron,
        total_calcium_mg=total_calcium,
        total_folate_mcg=total_folate,
        food_summary=summary,
        unrecognized_segments=unrecognized_list
    )


def parse_meal_blocks(
    breakfast: Optional[str] = None,
    lunch: Optional[str] = None,
    dinner: Optional[str] = None,
    others: Optional[str] = None
) -> DietTextParseResult:
    """
    Parses separate meal blocks (breakfast, lunch, dinner, snacks/others)
    into a unified 24-hour recall with detected foods and nutrient totals.
    """
    blocks = []
    if breakfast and breakfast.strip():
        blocks.append(f"Breakfast: {breakfast.strip()}")
    if lunch and lunch.strip():
        blocks.append(f"Lunch: {lunch.strip()}")
    if dinner and dinner.strip():
        blocks.append(f"Dinner: {dinner.strip()}")
    if others and others.strip():
        blocks.append(f"Snacks/Others: {others.strip()}")

    combined = "\n".join(blocks)
    res = parse_freeform_diet_text(combined)
    res.meal_blocks = MealBlocksInput(
        breakfast=breakfast,
        lunch=lunch,
        dinner=dinner,
        others=others
    )
    return res

