package tv.porkmas.core.porkcut

enum class PorkCut(
    val id: String,
    val label: String,
    val fact: String,
) {
    JOWL("jowl", "Jowl / cheek", "Jowl is the cheek muscle that makes guanciale and stays juicy through long cooking."),
    COLLAR("collar", "Neck / collar", "The collar sits at the neck and runs rich with fat and flavour between shoulder cuts."),
    SHOULDER("shoulder", "Shoulder (Boston butt)", "Boston butt is the upper shoulder, not the back end—pitmasters still smoke it low and slow."),
    PICNIC("picnic", "Hand / picnic hock", "Picnic shoulder is the lower front leg, ideal for pulled pork after a long braise or smoke."),
    LOIN("loin", "Loin", "Pork loin is a lean eye along the spine, best cooked quickly so it stays tender and juicy."),
    TENDERLOIN("tenderloin", "Tenderloin / fillet", "Tenderloin is the narrowest, leanest strip—cook fast over high heat or it dries out."),
    BELLY("belly", "Belly", "Pork belly is a layered cut of fat and meat cured into bacon or roasted for crackling."),
    RIBS("ribs", "Spare ribs", "Spare ribs extend from the belly toward the breast and take smoke and sauce beautifully."),
    CHUMP("chump", "Chump", "Chump is a steaks-friendly end of the leg—cheap, sturdy, and great for quick pan frying."),
    LEG("leg", "Leg / ham", "The hind leg cures into ham; fresh it roasts for sandwiches and holiday centrepieces."),
    HOCK("hock", "Hock / shank", "Ham hocks are collagen-rich shanks that melt into beans, soup, and stew."),
    TROTTER("trotter", "Trotters", "Trotters are pig feet—braised soft in soul food and crisped in Cantonese cooking."),
    BACK_FAT("back_fat", "Back fat", "Back fat renders into lard and bastes roasts with clean, mild pork fat flavour."),
    ;

    companion object {
        fun byId(id: String): PorkCut? = entries.firstOrNull { it.id == id }
    }
}