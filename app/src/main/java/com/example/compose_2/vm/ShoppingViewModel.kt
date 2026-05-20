package com.example.compose_2.vm
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// =========================================================================
// ლოგიკის ფენა: ShoppingViewModel (The Brain of the Screen)
// =========================================================================
//
// 💡 რატომ "ViewModel"?
// ეს კლასი პასუხისმგებელია ეკრანის მონაცემების შენახვასა და ბიზნეს ლოგიკაზე.
// მისი მთავარი სუპერძალა არის ის, რომ ცოცხლობს "Configuration Change"-ის
// (მაგალითად, ეკრანის შემოტრიალების, თემის შეცვლის) დროს. მონაცემები არ იკარგება!
//
// 💡 არქიტექტურული წესი: Separation of Concerns (პასუხისმგებლობების გაყოფა)
// ეკრანმა (UI-მ) არ უნდა იცოდეს როგორ იშლება ან ემატება პროდუქტი. UI მხოლოდ
// აჩვენებს იმას, რასაც ეს ViewModel აწვდის და ატყობინებს მომხმარებლის ქმედებებს.
// =========================================================================

class ShoppingViewModel : ViewModel() {

    // =========================================================================
    // 1. ენკაპსულაცია (Encapsulation) და მონაცემთა დაცვა
    // თითოეულ მდგომარეობას (State) ვყოფთ ორ ნაწილად: Private Mutable და Public Immutable.
    // =========================================================================

    // 🔴 PRIVATE MUTABLE STATEFLOW:
    // იწყება ქვედა ტირეთი (_). ის არის "ცვალებადი" (Mutable).
    // მისი მნიშვნელობის შეცვლა (ტექსტის ჩაწერა) შეუძლია *მხოლოდ* ამ ViewModel-ს შიგნიდან.
    private val _inputText = MutableStateFlow("")

    // 🟢 PUBLIC STATEFLOW (READ-ONLY):
    // მას არ აქვს ქვედა ტირე. ის არის "მხოლოდ წაკითხვადი" (Immutable).
    // .asStateFlow() აქცევს მას უსაფრთხო ნაკადად, რომელსაც UI (Compose) უსმენს.
    // UI-დან ვინმემ ხელით რომც მოინდომოს, ამ ცვლადში მონაცემს ვერ ჩაწერს.
    val inputText: StateFlow<String> = _inputText.asStateFlow()


    // იგივე პრინციპი პროდუქტების სიისთვის:
    // თავიდან სია არის ცარიელი (emptyList)
    private val _shoppingItems = MutableStateFlow<List<String>>(emptyList())
    val shoppingItems: StateFlow<List<String>> = _shoppingItems.asStateFlow()


    // =========================================================================
    // 2. ბიზნეს ფუნქციები (Business Logic / Events)
    // ფუნქციები, რომლებსაც UI გამოიძახებს მომხმარებლის ქმედებების საპასუხოდ.
    // =========================================================================

    /**
     * იძახება ყოველ ჯერზე, როცა მომხმარებელი TextField-ში ასოს აკრიფავს ან წაშლის.
     * @param newText ახალი ტექსტი, რომელიცTextField-ში წერია.
     */
    fun onTextChange(newText: String) {
        // .value-ს მეშვეობით ვანახლებთ ნაკადის მიმდინარე მნიშვნელობას
        _inputText.value = newText
    }

    /**
     * პროდუქტის სიაში დამატება.
     * იძახება "დამატება" ღილაკზე დაჭერისას.
     */
    fun addItem() {
        // .trim() აშორებს ტექსტს ფუჭ გამოტოვებებს (სფეისებს) თავში და ბოლოში
        val currentText = _inputText.value.trim()

        // ვალიდაცია: ვამოწმებთ, რომ ტექსტი ცარიელი ან მარტო სფეისები არ იყოს
        if (currentText.isNotBlank()) {

            // 💡 მნიშვნლოვანი სალექციო მომენტი (Immutability):
            // Compose-ში StateFlow-ს სიას პირდაპირ .add()-ით არ ვუცვლით შიგთავსს!
            // ჩვენ ვიღებთ ძველ სიას და ვუმატებთ ახალ ტექსტს (+ ოპერატორით).
            // ეს ქმნის სრულიად *ახალ* სიას (ობიექტს რეფერენსით).
            // Compose მხოლოდ ახალ ობიექტზე რეაგირებს და გადახატავს ეკრანს (Recomposition).
            _shoppingItems.value = _shoppingItems.value + currentText

            // პროდუქტის წარმატებით დამატების შემდეგ ინპუტის ველს ისევ ვასუფთავებთ
            _inputText.value = ""
        }
    }

    /**
     * პროდუქტის სიიდან წაშლა.
     * იძახება ნაგვის ურნის (IconButton) ღილაკზე დაჭერისას.
     * @param item კონკრეტული ტექსტი (პროდუქტი), რომელიც უნდა წაიშალოს.
     */
    fun removeItem(item: String) {
        // მინუს (-) ოპერატორით სიიდან ვყრით კონკრეტულ ელემენტს
        // აქაც იქმნება ახალი სია, რაც იწვევს UI-ს მომენტალურ განახლებას
        _shoppingItems.value = _shoppingItems.value - item
    }
}