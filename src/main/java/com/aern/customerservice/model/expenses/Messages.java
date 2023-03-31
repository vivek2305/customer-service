package com.aern.customerservice.model.expenses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.util.regex.Pattern;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Messages {

    public static final String transactionalRegex = "\\b(cr|credit|credited|dr|debit|debited|deposit|deposited|refund" +
            "|reversal|Withdrawal|sent|spent|received|paid)\\b";

    public static final String promotionalRegex = "\\b(offer|sale|discount|limited time|exclusive|loan|rera|hospital" +
            "|plan|rewards|points|lifetime|due|hurry|running|head|payable|energy|power|order|interest" +
            "|activating|outstanding|register|reserved|code|otp|cashback|service|business|lifestyle|win|society|plots" +
            "|prize|match|airport|property|investment|equipped|requesting|invest|migrated|network|awb|edition|admission" +
            "|xstream|fiber|invoice|generated|registration|instructions|homes|bhk|treat|locker|bookings|open|bonus" +
            "|required|wallet|congratulation|profit|term|secure|sodexo|netmeds|low|free|congratulations|insurance" +
            "|presidental|awaited|celebration|industries|coding|billion|super|credit|x-mas|1mgcash|class|smartwatch" +
            "|future|factory|styles|fresh|sip|lenskart|luck|medicals|gift|floor|schemes|servicing|neucoins|missed" +
            "|anytime|subscription|disabling|fun|deals|revised|rejected|pizza|baggage|voucher|airtel|pizzas|legal" +
            "|play|online|black|suprises|more|restore|begin|enquiry|click|search|protect|pay|product" +
            "|upto|summary|data|delivered|left|pack|week|month|year|subscribe|request|cdsl|nsdl|save|experience" +
            "|one time password|charged|passenger|check|pre-approved|autopay|duration|every|special|finance" +
            "|deal|private|public|help|questions|application|result|mb|personalise|tomorrow|trade|hi|create|track" +
            "|limited|period|flying|access|services|best|things|see|complete|record|ride|test|kyc|store" +
            "|arriving|shipment|profile|short|minute|document|guest|big|location|better|stay" +
            "|mon|feeback|pin|digit|fashion|heat|#|excludes|club|pending|opportunity|name|start|work|fares" +
            "|confirmed|gentle|genuine|flight|limit|good|bad|tired|manager|want|understand|joining|won|career|large" +
            "|city|cities|tnc|terms|conditions|travel|released|buy|now|later|t&c|know|pickup|unwanted" +
            "|health|activate|automatic|hear|movie|wishlist|student|email|spare|customer|friend|password|change" +
            "|upgrade|renew|avail|only|website|enjoy|valid|doorstep|tap|usd|expiry|expire|need|love|recharge|jio" +
            "|data alert!|forbes|villa|drive|mpin|highspeed|stop|stock|not issued|international|reactivation|scheduled" +
            "|freshcash|cutlet|portal|facilitates|blocked|reactivate|delivery|selected|company|school|captain" +
            "|taxpayer)\\b";
    private String address;
    public String body;
    private Long date;

    public boolean isPromotionalMessage() {
        Pattern pattern = Pattern.compile(promotionalRegex, Pattern.CASE_INSENSITIVE);
        return pattern.matcher(body).find();
    }

    public boolean isTransactionalMessage() {
        Pattern pattern = Pattern.compile(transactionalRegex,Pattern.CASE_INSENSITIVE);
        return pattern.matcher(body).find();
    }
}