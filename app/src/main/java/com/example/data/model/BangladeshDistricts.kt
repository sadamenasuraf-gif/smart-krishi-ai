package com.example.data.model

data class BangladeshDistrict(
    val id: String,
    val nameBn: String,
    val divisionBn: String,
    val latitude: Double,
    val longitude: Double
)

object BangladeshDistricts {
    val all: List<BangladeshDistrict> = listOf(
        BangladeshDistrict("dhaka", "ঢাকা", "ঢাকা বিভাগ", 23.8103, 90.4125),
        BangladeshDistrict("gazipur", "গাজীপুর", "ঢাকা বিভাগ", 24.0023, 90.4264),
        BangladeshDistrict("tangail", "টাঙ্গাইল", "ঢাকা বিভাগ", 24.2513, 89.9167),
        BangladeshDistrict("faridpur", "ফরিদপুর", "ঢাকা বিভাগ", 23.6071, 89.8429),
        BangladeshDistrict("chattogram", "চট্টগ্রাম", "চট্টগ্রাম বিভাগ", 22.3569, 91.7832),
        BangladeshDistrict("cumilla", "কুমিল্লা", "চট্টগ্রাম বিভাগ", 23.4607, 91.1809),
        BangladeshDistrict("coxsbazar", "কক্সবাজার", "চট্টগ্রাম বিভাগ", 21.4272, 92.0058),
        BangladeshDistrict("noakhali", "নোয়াখালী", "চট্টগ্রাম বিভাগ", 22.8696, 91.0994),
        BangladeshDistrict("rajshahi", "রাজশাহী", "রাজশাহী বিভাগ", 24.3745, 88.6042),
        BangladeshDistrict("bogura", "বগুড়া", "রাজশাহী বিভাগ", 24.8465, 89.3776),
        BangladeshDistrict("naogaon", "নওগাঁ", "রাজশাহী বিভাগ", 24.7936, 88.9318),
        BangladeshDistrict("pabna", "পাবনা", "রাজশাহী বিভাগ", 24.0064, 89.2372),
        BangladeshDistrict("khulna", "খুলনা", "খুলনা বিভাগ", 22.8456, 89.5403),
        BangladeshDistrict("jashore", "যশোর", "খুলনা বিভাগ", 23.1664, 89.2081),
        BangladeshDistrict("kushtia", "কুষ্টিয়া", "খুলনা বিভাগ", 23.9013, 89.1205),
        BangladeshDistrict("satkhira", "সাতক্ষীরা", "খুলনা বিভাগ", 22.7185, 89.0705),
        BangladeshDistrict("sylhet", "সিলেট", "সিলেট বিভাগ", 24.8949, 91.8687),
        BangladeshDistrict("sunamganj", "সুনামগঞ্জ", "সিলেট বিভাগ", 25.0658, 91.3950),
        BangladeshDistrict("rangpur", "রংপুর", "রংপুর বিভাগ", 25.7439, 89.2752),
        BangladeshDistrict("dinajpur", "দিনাজপুর", "রংপুর বিভাগ", 25.6217, 88.6354),
        BangladeshDistrict("barishal", "বরিশাল", "বরিশাল বিভাগ", 22.7010, 90.3535),
        BangladeshDistrict("patuakhali", "পটুয়াখালী", "বরিশাল বিভাগ", 22.3596, 90.3299),
        BangladeshDistrict("mymensingh", "ময়মনসিংহ", "ময়মনসিংহ বিভাগ", 24.7471, 90.4203),
        BangladeshDistrict("jamalpur", "জামালপুর", "ময়মনসিংহ বিভাগ", 24.9375, 89.9378)
    )

    fun findById(id: String): BangladeshDistrict =
        all.find { it.id == id } ?: all.first()
}
