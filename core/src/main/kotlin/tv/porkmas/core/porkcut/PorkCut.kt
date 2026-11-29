package tv.porkmas.core.porkcut

enum class PorkCut(
    val id: String,
    val label: String,
    val fact: String,
) {
    JOWL("jowl", "Jowl / cheek", "Jowl is cheek meat so rich it could host its own talk show — then melt on toast."),
    COLLAR("collar", "Neck / collar", "Collar is the neck's secret ham halo — butcher royalty hiding in plain sight."),
    SHOULDER("shoulder", "Shoulder (Boston butt)", "Boston butt is the shoulder, not the rear — geography lied, barbecue forgave."),
    PICNIC("picnic", "Hand / picnic hock", "Picnic shoulder: the arm you'd invite to a bonfire if arms could RSVP."),
    LOIN("loin", "Loin", "Pork loin is Sunday applause on a weekday — lean, mild, weirdly comforting."),
    TENDERLOIN("tenderloin", "Tenderloin / fillet", "Tenderloin is the shy superhero of pork — sear fast before it vanishes."),
    BELLY("belly", "Belly", "Belly becomes bacon; civilization owes it seasonal greetings."),
    RIBS("ribs", "Spare ribs", "Spare ribs absorb sauce like sponges with doctorates in flavor."),
    CHUMP("chump", "Chump", "Chump steaks are the bum end's bargain beauties — honest, odd, delicious."),
    LEG("leg", "Leg / ham", "Gammon leg: half the drama, all the holiday glory."),
    HOCK("hock", "Hock / shank", "Ham hocks turn broth into a hug that forgot it was soup."),
    TROTTER("trotter", "Trotters", "Crispy trotters crunch like edible percussion — respect your dentist."),
    BACK_FAT("back_fat", "Back fat", "Rendered back fat is roast-potato rocket fuel in liquid form."),
    ;

    companion object {
        fun byId(id: String): PorkCut? = entries.firstOrNull { it.id == id }
    }
}