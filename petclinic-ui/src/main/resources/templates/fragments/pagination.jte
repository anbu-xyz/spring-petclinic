@import uk.anbu.spring.sample.petclinic.ui.Messages

@param String baseUrl
@param int currentPage
@param int totalPages

@if(totalPages > 1)
    <div>
        <span>${Messages.get("pages")}</span>
        <span>[</span>
        @for(int i = 1; i <= totalPages; i++)
            @if(currentPage != i)
                <a href="${baseUrl + i}">${i}</a>
            @else
                <span>${i}</span>
            @endif
        @endfor
        <span>]&nbsp;</span>
        @if(currentPage > 1)
            <a href="${baseUrl + 1}" title="${Messages.get("first")}" class="fa fa-fast-backward"></a>
            <a href="${baseUrl + (currentPage - 1)}" title="${Messages.get("previous")}" class="fa fa-step-backward"></a>
        @else
            <span title="${Messages.get("first")}" class="fa fa-fast-backward"></span>
            <span title="${Messages.get("previous")}" class="fa fa-step-backward"></span>
        @endif
        @if(currentPage < totalPages)
            <a href="${baseUrl + (currentPage + 1)}" title="${Messages.get("next")}" class="fa fa-step-forward"></a>
            <a href="${baseUrl + totalPages}" title="${Messages.get("last")}" class="fa fa-fast-forward"></a>
        @else
            <span title="${Messages.get("next")}" class="fa fa-step-forward"></span>
            <span title="${Messages.get("last")}" class="fa fa-fast-forward"></span>
        @endif
    </div>
@endif
