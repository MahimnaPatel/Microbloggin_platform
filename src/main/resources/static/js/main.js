/**
Copyright (c) 2024 Sami Menik, PhD. All rights reserved.

This is a project developed by Dr. Menik to give the students an opportunity to apply database concepts learned in the class in a real world project. Permission is granted to host a running version of this software and to use images or videos of this work solely for the purpose of demonstrating the work to potential employers. Any form of reproduction, distribution, or transmission of the software's source code, in part or whole, without the prior written consent of the copyright owner, is strictly prohibited.
*/
// Make sure the dom is loaded.
document.addEventListener('DOMContentLoaded', function () {
    // submittable is expected to be text fields.
    var submittables = document.getElementsByClassName('submittable');
    for (var submittable of submittables) {
        // Make text field submit the enclosing form when the enter key is pressed.
        submittable.addEventListener('keydown', function (e) {
            // Check if Enter was pressed without the Shift key
            if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault(); // Prevent new lines.
                this.form.submit(); // Submit the form.
                console.log(this.form + ' was submitted.');
            }
        });
    }

    // --- Heart and Bookmark AJAX intercept (added) ---
    document.querySelectorAll('.post-actions form').forEach(function(form) {
        var action = form.getAttribute('action');
        if (action && (action.includes('/heart/') || action.includes('/bookmark/'))) {
            form.addEventListener('submit', function(e) {
                e.preventDefault();
                var currentAction = form.getAttribute('action');
                fetch(currentAction, { method: 'GET' })
                    .then(function(response) {
                        if (response.ok) {
                            var btn = form.querySelector('button');
                            if (currentAction.includes('/heart/')) {
                                var postActions = form.closest('.post-actions');
                                var counts = postActions.querySelectorAll('.action-count');
                                var countElem = counts[1]; // second count = hearts count
                                if (currentAction.includes('/heart/true')) {
                                    btn.classList.remove('far');
                                    btn.classList.add('fa');
                                    btn.style.color = '#e0245e';
                                    if (countElem) countElem.innerText = parseInt(countElem.innerText) + 1;
                                    form.setAttribute('action', currentAction.replace('/heart/true', '/heart/false'));
                                } else {
                                    btn.classList.remove('fa');
                                    btn.classList.add('far');
                                    btn.style.color = '';
                                    if (countElem) countElem.innerText = parseInt(countElem.innerText) - 1;
                                    form.setAttribute('action', currentAction.replace('/heart/false', '/heart/true'));
                                }
                            } else if (currentAction.includes('/bookmark/')) {
                                if (currentAction.includes('/bookmark/true')) {
                                    btn.classList.remove('far');
                                    btn.classList.add('fa');
                                    btn.style.color = '#1da1f2';
                                    form.setAttribute('action', currentAction.replace('/bookmark/true', '/bookmark/false'));
                                } else {
                                    btn.classList.remove('fa');
                                    btn.classList.add('far');
                                    btn.style.color = '';
                                    form.setAttribute('action', currentAction.replace('/bookmark/false', '/bookmark/true'));
                                }
                            }
                        }
                    });
            });
        }
    });

});