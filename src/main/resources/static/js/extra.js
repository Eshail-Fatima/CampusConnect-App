// Edit profile, events, lost and found, admin analytics.
(async () => {
    if (!CampusConnect.token()) return;
    const $ = (id) => document.getElementById(id);
    const fail = (e) => { CampusConnect.showAlert($('pageAlert'), e.message, 'danger'); scrollTo(0, 0); };
    const el = (tag, cls, text) => Object.assign(document.createElement(tag), { className: cls, textContent: text });

    async function loadPosts() {
        const posts = await CampusConnect.api('/api/posts');
        $('eventList').replaceChildren();
        $('lostList').replaceChildren();
        posts.forEach((p) => {
            const card = el('article', 'card card-body', '');
            card.append(el('h2', 'h5', (p.type === 'EVENT' ? '' : p.type + ': ') + p.title),
                el('p', 'mb-1', p.details || ''),
                el('p', 'mb-1', p.place + ', ' + p.date + (p.time ? '. Arrive before ' + p.time : '')),
                el('small', 'text-secondary', 'Posted by ' + p.owner));
            if (p.canDelete) {
                const button = el('button', 'btn btn-sm btn-outline-danger mt-2 align-self-start', 'Delete');
                button.onclick = () => confirm('Delete this post?') &&
                    CampusConnect.api('/api/posts/' + p.id, { method: 'DELETE' }).then(loadPosts).catch(fail);
                card.append(button);
            }
            $(p.type === 'EVENT' ? 'eventList' : 'lostList').append(card);
        });
    }

    document.querySelectorAll('.postForm').forEach((form) => form.addEventListener('submit', async (event) => {
        event.preventDefault();
        const body = Object.fromEntries(new FormData(form));
        body.reportingTime = body.reportingTime || null;
        try {
            await CampusConnect.api('/api/posts', { method: 'POST', body });
            form.reset();
            await loadPosts();
        } catch (error) { fail(error); }
    }));

    $('editProfile').onclick = async () => {
        const me = await CampusConnect.api('/api/profile');
        const universities = await CampusConnect.api('/api/universities');
        $('universityId').replaceChildren(...universities.map((u) => new Option(u.name, u.id, false, u.id === me.universityId)));
        ['fullName', 'campus', 'department', 'semester'].forEach((key) => $(key).value = me[key] ?? '');
        const isStudent = me.role === 'STUDENT';
        $('semesterGroup').style.display = isStudent ? '' : 'none';
        $('semester').required = isStudent;
        $('profilePrompt').classList.remove('d-none');
        $('profilePrompt').scrollIntoView();
    };

    try {
        const me = await CampusConnect.api('/api/profile');
        $('greeting').textContent = 'Welcome, ' + me.fullName;
        $('eventForm').classList.toggle('d-none', !['ADMIN', 'PUBLISHER'].includes(me.role));
        const statLinks = document.querySelectorAll('[data-section="stats"]');
        if (me.role !== 'ADMIN') statLinks.forEach((link) => link.remove());
        await loadPosts();
        if (me.role !== 'ADMIN') return;
        const draw = async () => {
            const s = await CampusConnect.api('/api/admin/stats');
            $('summary').textContent = `Users: ${s.total}. Active this week: ${s.active}. Engagement: ${s.engagement}%`;
            [['roleChart', 'pie', s.roles], ['deptChart', 'bar', s.departments]].forEach(([id, type, data]) => {
                Chart.getChart(id)?.destroy();
                new Chart($(id), { type, data: { labels: Object.keys(data), datasets: [{ label: 'Users', data: Object.values(data),
                    backgroundColor: ['#1f6b4a', '#c9a227', '#6aa88a', '#7a4e2d'] }] } });
            });
        };
        statLinks.forEach((link) => link.addEventListener('click', () => draw().catch(fail)));
        if (location.hash === '#stats') { statLinks[0].click(); }
    } catch (error) { fail(error); }
})();
