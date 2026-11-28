$(document).ready(function () {
    initializeDatePicker("#job-offer-proposed-start-date", "yyyy-mm-dd");
    initializeDatePicker("#job-offer-expiration-date", "yyyy-mm-dd");

    initializeDocumentUpload();

    $("#job-offer-applicant").on("change", function () {
        const selectedOption = $(this).find("option:selected");

        const appliedJob = selectedOption.attr("data-applied-job") || "";
        const location = selectedOption.attr("data-location") || "";

        $("#job-offer-applied-job").val(appliedJob);
        $("#job-offer-work-location").val(location);
    });

    function validateForm() {
        const form = $("#add-job-offer-form")[0];
        let valid = form.checkValidity();

        const proposedStartDate = $("#job-offer-proposed-start-date")[0];
        const expirationDate = $("#job-offer-expiration-date")[0];

        // Validate proposed start date
        const psDate = proposedStartDate.value.trim();
        const psMatch = psDate.match(/^(\d{4})-(\d{2})-(\d{2})$/);

        let validStartDate = false;

        if (psMatch) {
            const [, yyyy, mm, dd] = psMatch;
            const parsedDate = new Date(+yyyy, +mm - 1, +dd);

            validStartDate = parsedDate.getFullYear() === +yyyy
                && parsedDate.getMonth() === +mm - 1
                && parsedDate.getDate() === +dd;
        }

        proposedStartDate.setCustomValidity(!psDate ? "Required" : validStartDate
            ? ""
            : "Please select a valid proposed start date."
        );

        $(proposedStartDate).next(".form-control")
            .toggleClass("is-invalid", !validStartDate);

        if (!validStartDate) {
            valid = false;
        }

        // Validate expiration date (optional)
        const expDate = expirationDate.value.trim();
        const expMatch = expDate.match(/^(\d{4})-(\d{2})-(\d{2})$/);

        let validExpirationDate = false;

        if (expMatch) {
            const [, yyyy, mm, dd] = expMatch;
            const parsedDate = new Date(+yyyy, +mm - 1, +dd);

            validExpirationDate = parsedDate.getFullYear() === +yyyy
                && parsedDate.getMonth() === +mm - 1
                && parsedDate.getDate() === +dd;
        }

        expirationDate.setCustomValidity(!expDate ? "" : validExpirationDate
            ? ""
            : "Please select a valid expiration date."
        );

        $(expirationDate).next(".form-control")
            .toggleClass("is-invalid", !validExpirationDate);

        if (!validExpirationDate) {
            valid = false;
        }

        // Expiration date must not be earlier than proposed start date
        if (validStartDate && validExpirationDate && psDate && expDate && expDate < psDate) {
            expirationDate.setCustomValidity(
                "Expiration date must not be earlier than the proposed start date."
            );

            $(expirationDate).addClass("is-invalid");
            valid = false;
        }

        form.classList.add("was-validated");

        if (!valid) {
            form.reportValidity();
            return false;
        }

        return true;
    }

    $("#add-job-offer-btn").on("click", function () {

        if (!validateForm()) {
            return;
        }

        const request = buildApplicantOfferRequest();

        console.log(request);
        createJobOffer(request);
    });

    $("#back-client-btn").on("click", function (e) {
        e.preventDefault();

        showConfirmPopup(
            "Leave this page?",
            "Your unsaved job offer data will be lost.",
            () => window.location.href = $(this).data("url")
        );
    });

    function buildApplicantOfferRequest() {
        return {
            applicantId: $("#job-offer-applicant").val(),
            hiringManagerId: $("#job-offer-hiring-manager").val(),
            positionTitle: $("#job-offer-applied-job").val(),
            employmentType: $("#job-offer-employment-type").val(),
            proposedSalary: $("#job-offer-proposed-salary").val(),
            salaryPeriod: $("#job-offer-salary-period").val(),
            workLocation: $("#job-offer-work-location").val(),
            proposedStartDate: $("#job-offer-proposed-start-date").val(),
            expirationDate: $("#job-offer-expiration-date").val(),
            offerNotes: $("#interview-notes").val().trim(),

            offerFileName: uploadRequest?.original_filename ?? null,
            offerLetterUrl: uploadRequest?.secure_url ?? null,
            offerLetterPublicId: uploadRequest?.secure_url
                ? uploadRequest.secure_url
                    .split("/")
                    .pop()
                    .replace(/\.[^/.]+$/, "")
                : null
        };
    }

    function createJobOffer(request) {

        $.ajax({
            url: "/api/v1/offer/create-job-offer",
            type: "POST",
            contentType: "application/json",
            data: JSON.stringify(request),

            success: function (response) {
                console.log("Applicant job offer created successfully.", response);
                showSuccessThenRedirectPopup(
                    "Success",
                    response.returnMessage,
                    () => {
                        window.location.href = "/app/portal/hr-recruitment/offer-management";
                    }
                );
            },

            error: function (xhr) {
                console.error("Failed to create job offer.", xhr.responseJSON);
                let message = "Unable to create job offer.";

                if (xhr.responseJSON && xhr.responseJSON.message) {
                    message = xhr.responseJSON.message;
                }

                showErrorPopup("Error", message);
            }
        });
    }
});