@import java.util.List
@import java.util.Locale
@import uk.anbu.spring.sample.petclinic.ui.Messages
@import org.springframework.validation.BindingResult

@param String label
@param String name
@param List<String> items
@param String selected
@param BindingResult bindingResult

!{var invalid = bindingResult != null && bindingResult.hasFieldErrors(name);}
<div class="${invalid ? "form-group has-error" : "form-group"}">
    <label class="col-sm-2 control-label" for="${name}">${label}</label>
    <div class="col-sm-10">
        <select id="${name}" name="${name}">
            @for(String item : items)
                <option value="${item}" selected="${item.equals(selected)}">${item.toLowerCase(Locale.ROOT)}</option>
            @endfor
        </select>
        @if(invalid)
            <span class="fa fa-remove form-control-feedback" aria-hidden="true"></span>
            <span class="help-inline">${Messages.get(bindingResult.getFieldError(name))}</span>
        @else
            <span class="fa fa-ok form-control-feedback" aria-hidden="true"></span>
        @endif
    </div>
</div>
