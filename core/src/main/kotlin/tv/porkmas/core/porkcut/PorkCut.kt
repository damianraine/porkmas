package tv.porkmas.core.porkcut

enum class PorkCut(
    val id: String,
    val label: String,
    val fact: String,
) {
    JOWL("jowl", "Jowl / cheek", "Slow-cooked jowl beats rashers for a hero croque-monsieur."),
    COLLAR("collar", "Neck / collar", "The collar is the pork shoulder's classy northern cousin."),
    SHOULDER("shoulder", "Shoulder (Boston butt)", "Americans say Boston butt — it's the shoulder, not the rear!"),
    PICNIC("picnic", "Hand / picnic hock", "Picnic shoulder loves low-and-slow; bring mustard rolls."),
    LOIN("loin", "Loin", "A pork loin is the weekday roast that still feels like Sunday."),
    TENDERLOIN("tenderloin", "Tenderloin / fillet", "Tiny but mighty — sear fast, rest, swoon."),
    BELLY("belly", "Belly", "Belly becomes streaky bacon; civilization should say thank you."),
    RIBS("ribs", "Spare ribs", "Spare ribs forgive enthusiastic barbecue sauce abuse."),
    CHUMP("chump", "Chump", "Chump steaks are the bum end's bargain beauties."),
    LEG("leg", "Leg / ham", "A proper gammon leg is half the drama, all the glory."),
    HOCK("hock", "Hock / shank", "Ham hocks turn soups into hug-in-a-bowl."),
    TROTTER("trotter", "Trotters", "Crispy trotters: crunch now, thank your dentist later."),
    BACK_FAT("back_fat", "Back fat", "Rendered back fat is liquid gold for roast potatoes."),
    ;

    companion object {
        fun byId(id: String): PorkCut? = entries.firstOrNull { it.id == id }
    }
}