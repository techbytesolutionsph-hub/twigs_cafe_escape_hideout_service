$(document).ready(function () {
    initializeMaxTodayDatePicker2(
        '.scheduleJobOfferForm [name="interviewDate"]',
        "Select schedule date"
    );

    initializeTimePicker(
        '.scheduleJobOfferForm [name="interviewTime"]',
        "Select schedule time"
    );

    initializeMaxTodayDatePicker2(
        '.rescheduleJobOfferForm [name="interviewDate"]',
        "Select schedule date"
    );

    initializeTimePicker(
        '.rescheduleJobOfferForm [name="interviewTime"]',
        "Select schedule time"
    );

    $(document).on('click', '.scheduleJobOfferForm .btn-glossy-cancel', function () {
        const form = $(this).closest('.scheduleJobOfferForm');

        form[0].reset();

        form.find('.is-invalid, .is-valid').removeClass('is-invalid is-valid');
        form.find('.invalid-feedback, .valid-feedback').hide();

        const method = form.find('[name="callMethod"]');

        if (method.length) {
            updateMeetingLink(method);
        }
    });

    /* Edit interview notes */
    $(document).on('click', '.editNotesBtn', function () {
        const modal = $(this).closest('.view-job-offer-modal');

        modal.find('.notesDisplay').hide();
        modal.find('.editNotesBtn').hide();
        modal.find('.notesEdit').show();
    });

    $(document).on('click', '.cancelNotesBtn', function () {
        const modal = $(this).closest('.view-job-offer-modal');

        modal.find('.notesEdit').hide();
        modal.find('.notesDisplay').show();
        modal.find('.editNotesBtn').show();
    });

    /* Save interview notes */
    $(document).on('click', '.saveNotesBtn', function () {
        const modal = $(this).closest('.view-job-offer-modal');

        const jobOrderNo = $(this)
            .closest('.view-job-offer-modal')
            .find('input[name="jobOrderNo"]')
            .val();

        const offerNotes = modal.find('.notesTextarea').val();

        updateJobOfferNotes(jobOrderNo, offerNotes, modal);
    });


    const meetingMethodSelector = '.scheduleJobOfferForm [name="callMethod"], .rescheduleJobOfferForm [name="callMethod"]';

    $(document).on('change', meetingMethodSelector, function () {
        updateMeetingLink($(this));
    });

    $(document).on('shown.bs.modal', '.modal', function () {
        const method = $(this).find(meetingMethodSelector);

        if (method.length) {
            updateMeetingLink(method);
        }
    });

    function updateMeetingLink(method) {
        const form = method.closest('form');
        const isOnlineMeeting = method.val() === 'ONLINE_MEETING';
        const meetingLink = form.find('[name="meetingLink"]');
        const meetingLinkContainer = meetingLink.closest('.col-12');

        meetingLinkContainer.toggle(isOnlineMeeting);
        meetingLink.prop('required', isOnlineMeeting);

        if (!isOnlineMeeting) {
            meetingLink.val('');
            meetingLink.removeClass('is-invalid is-valid');
            meetingLink.nextAll('.invalid-feedback').first().hide();
        }
    }

    $(document).on('input change', '.scheduleJobOfferForm [required]', function () {
        validateField($(this));
    });

    $(document).on('click', '.submit-btn', function (event) {
        event.preventDefault();

        const button = $(this);
        const form = button.closest('form');

        if (!validateScheduleJobOfferForm(form)) {
            return;
        }

        const request = form.hasClass('rescheduleJobOfferForm')
            ? populateEditJobOfferForm(form)
            : populateScheduleJobOfferRequest(form);

        const url = button.attr('href');
        const method = button.data('method');
        const callback = "/app/portal/hr-recruitment/offer-management";

        console.log(url);
        console.log(method);
        console.log(callback);
        console.log(request);

        submitRequest(request, url, method, callback);
    });

    $(document).on('click', '.accepted-btn', function (event) {
        event.preventDefault();

        const button = $(this);
        const modal = button.closest('.modal');
        const row = button.closest('tr');

        const request = {
            jobOrderNo: modal.find('.view-job-offer-jo-number').val(),
            offerStatus: 'ACCEPTED',
            offerCalls: [{
                id: row.find('.view-job-offer-id').val(),
                callStatus: 'COMPLETED'
            }]
        };

        const url = button.attr('href');
        const method = button.data('method');
        const callback = "/app/portal/hr-recruitment/offer-management";

        console.log(request);

        submitRequest(request, url, method, callback);
    });

    $(document).on('click', '.declined-btn', function (event) {
        event.preventDefault();

        const button = $(this);
        const modal = button.closest('.modal');
        const row = button.closest('tr');

        const request = {
            jobOrderNo: modal.find('.view-job-offer-jo-number').val(),
            offerStatus: 'DECLINED',
            offerCalls: [{
                id: row.find('.view-job-offer-id').val(),
                callStatus: 'CANCELLED'
            }]
        };

        const url = button.attr('href');
        const method = button.data('method');
        const callback = "/app/portal/hr-recruitment/offer-management";

        console.log(request);

        submitRequest(request, url, method, callback);
    });

    function validateField(field) {
        const value = field.val()?.toString().trim() || '';
        let isValid = value !== '';

        if (field.attr('name') === 'meetingLink' && isValid) {
            try {
                const url = new URL(value);
                isValid = ['http:', 'https:'].includes(url.protocol)
                    && url.hostname.includes('.');
            } catch (e) {
                isValid = false;
            }
        }

        field.toggleClass('is-invalid', !isValid);
        field.toggleClass('is-valid', isValid);
        field.nextAll('.invalid-feedback').first().toggle(!isValid);

        return isValid;
    }

    function validateScheduleJobOfferForm(form) {
        let isValid = true;

        form.find('[required]:visible').each(function () {
            if (!validateField($(this))) {
                isValid = false;
            }
        });

        return isValid;
    }

    function populateEditJobOfferForm(form) {
        return {
            jobOrderNo: form.find('[name="jobOrderNo"]').val(),
            offerCalls: [
                {
                    id: form.find('[name="offerCallId"]').val(),
                    callMethod: form.find('[name="callMethod"]').val(),
                    callStatus: form.find('[name="callStatus"]').val(),
                    callDate: form.find('[name="interviewDate"]').val(),
                    callTime: form.find('[name="interviewTime"]').val(),
                    meetingLink: form.find('[name="meetingLink"]').val(),
                }
            ]
        };
    }

    function populateScheduleJobOfferRequest(form) {
        return {
            jobOrderNo: form.find('[name="jobOrderNo"]').val(),
            callMethod: form.find('[name="callMethod"]').val(),
            callStatus: form.find('[name="callStatus"]').val(),
            callDate: form.find('[name="interviewDate"]').val(),
            callTime: form.find('[name="interviewTime"]').val(),
            meetingLink: form.find('[name="meetingLink"]').val()
        };
    }

    function updateJobOfferNotes(jobOrderNo, offerNotes, modal) {
        $.ajax({
            url: '/api/v1/offer/update-job-offer-notes',
            type: 'PUT',
            contentType: 'application/json',
            data: JSON.stringify({
                jobOrderNo: jobOrderNo,
                offerNotes: offerNotes
            }),
            success: function () {
                modal.find('.notesDisplay')
                    .text(offerNotes || 'No notes available.');

                modal.find('.notesEdit').hide();
                modal.find('.notesDisplay').show();
                modal.find('.editNotesBtn').show();

                console.log('Job offer notes updated successfully.');
            },
            error: function (xhr) {
                console.error('Failed to update job offer notes:', xhr.responseText);
                showErrorPopup("Error", 'Failed to update job offer notes. Please try again.');
            }
        });
    }
});