// Dashboard: profile gate, feed, and the three placeholder sections.

const NAV = [
    { id: 'feed', label: 'Feed' },
    { id: 'study', label: 'StudyVault' },
    { id: 'events', label: 'Events' },
    { id: 'lost', label: 'Lost and found' },
    { id: 'leaders', label: 'Leadership' },
    { id: 'stats', label: 'Analytics' },
    { id: 'voice', label: 'Campus Voice' },
    { id: 'profile', label: 'Profile' }
];

if (!CampusConnect.requireAuth()) {
    // requireAuth already sent the browser to the login page.
} else {
    initDashboard();
}

function initDashboard() {

const pageAlert = document.getElementById('pageAlert');
let currentProfile = null;

document.getElementById('logoutBtn').addEventListener('click', CampusConnect.logout);
buildNav(document.getElementById('desktopNav'));
buildNav(document.getElementById('mobileNavLinks'));
document.getElementById('profileForm').addEventListener('submit', saveProfile);
document.getElementById('announcementForm').addEventListener('submit', postAnnouncement);
document.getElementById('searchForm').addEventListener('submit', (event) => {
    event.preventDefault();
    loadAnnouncements();
});

const storedName = localStorage.getItem('fullName');
if (storedName) {
    document.getElementById('userName').textContent = storedName;
}

start();

async function start() {
    await loadProfile();
    const requested = location.hash.replace('#', '');
    const known = NAV.some((item) => item.id === requested);
    showSection(known ? requested : 'feed');
    await loadAnnouncements();
}

function buildNav(container) {
    NAV.forEach((item) => {
        const link = document.createElement('a');
        link.className = 'nav-link';
        link.href = '#' + item.id;
        link.dataset.section = item.id;
        link.textContent = item.label;
        link.addEventListener('click', (event) => {
            event.preventDefault();
            showSection(item.id);
            const drawer = bootstrap.Offcanvas.getInstance(document.getElementById('mobileNav'));
            if (drawer) {
                drawer.hide();
            }
        });
        container.appendChild(link);
    });
}

function showSection(id) {
    document.querySelectorAll('[data-panel]').forEach((panel) => {
        panel.classList.toggle('d-none', panel.dataset.panel !== id);
    });
    document.querySelectorAll('[data-section]').forEach((link) => {
        link.classList.toggle('active', link.dataset.section === id);
    });
    history.replaceState(null, '', '#' + id);
}

async function loadProfile() {
    try {
        currentProfile = await CampusConnect.api('/api/profile');
        if (!currentProfile) {
            return;
        }
        document.getElementById('userName').textContent = currentProfile.fullName;
        document.getElementById('userRole').textContent = currentProfile.role;
        renderProfile(currentProfile);
        const incomplete = isIncomplete(currentProfile);
        document.getElementById('profilePrompt').classList.toggle('d-none', !incomplete);
        if (incomplete) {
            fillProfileForm(currentProfile);
            await loadUniversities();
        }
        const canPost = currentProfile.role === 'PUBLISHER' || currentProfile.role === 'ADMIN';
        document.getElementById('announcementForm').classList.toggle('d-none', !canPost);
    } catch (error) {
        CampusConnect.showAlert(pageAlert, error.message, 'danger');
    }
}

function isIncomplete(profile) {
   return !profile.universityId || !profile.campus || !profile.department || (profile.role !== 'ADMIN' && profile.semester == null);
   }

function renderProfile(profile) {
    const details = document.getElementById('profileDetails');
    details.replaceChildren();
    const rows = [
        ['Name', profile.fullName],
        ['Email', profile.email],
        ['Role', profile.role],
        ['University', profile.universityName || 'Not set'],
        ['Campus', profile.campus || 'Not set'],
        ['Department', profile.department || 'Not set'],
        ['Semester', profile.semester == null ? 'Not set' : String(profile.semester)]
    ];
        const visibleRows = profile.role === 'ADMIN'
            ? rows.filter(([label]) => label !== 'Semester')
            : rows;
        visibleRows.forEach(([label, value]) => {
        const term = document.createElement('dt');
        term.className = 'col-sm-3';
        term.textContent = label;
        const description = document.createElement('dd');
        description.className = 'col-sm-9';
        description.textContent = value;
        details.append(term, description);
    });
}

function fillProfileForm(profile) {
    document.getElementById('campus').value = profile.campus || '';
    document.getElementById('department').value = profile.department || '';
    document.getElementById('semester').value = profile.semester == null ? '' : profile.semester;

    const isAdmin = profile.role === 'ADMIN';
        document.getElementById('semesterGroup').style.display = isAdmin ? 'none' : '';
        document.getElementById('semester').required = !isAdmin;
}

async function loadUniversities() {
    const select = document.getElementById('universityId');
    const universities = await CampusConnect.api('/api/universities');
    if (!universities) {
        return;
    }
    select.replaceChildren();
    const placeholder = document.createElement('option');
    placeholder.value = '';
    placeholder.textContent = universities.length ? 'Choose a university' : 'No universities yet';
    select.appendChild(placeholder);
    universities.forEach((university) => {
        const option = document.createElement('option');
        option.value = String(university.id);
        option.textContent = university.name;
        if (currentProfile && currentProfile.universityId === university.id) {
            option.selected = true;
        }
        select.appendChild(option);
    });
}

async function saveProfile(event) {
    event.preventDefault();
    CampusConnect.hideAlert(pageAlert);
    const button = event.target.querySelector('button');
    button.disabled = true;
    try {
        currentProfile = await CampusConnect.api('/api/profile', {
            method: 'PUT',
            body: {
                fullName: document.getElementById('fullName').value.trim(),
                universityId: Number(document.getElementById('universityId').value),
                campus: document.getElementById('campus').value.trim(),
                department: document.getElementById('department').value.trim(),
                semester: document.getElementById('semesterGroup').style.display === 'none'
                    ? null
                    : Number(document.getElementById('semester').value)
            }
        });
        if (!currentProfile) {
            return;
        }
        renderProfile(currentProfile);
        document.getElementById('userName').textContent = currentProfile.fullName;
        document.getElementById('profilePrompt').classList.add('d-none');
        CampusConnect.showAlert(pageAlert, 'Profile saved.', 'success');
        await loadAnnouncements();
    } catch (error) {
        CampusConnect.showAlert(pageAlert, error.message, 'danger');
    } finally {
        button.disabled = false;
    }
}

async function loadAnnouncements() {
    const feed = document.getElementById('feed');
    const search = document.getElementById('search').value.trim();
    const path = search ? '/api/announcements?search=' + encodeURIComponent(search) : '/api/announcements';
    try {
        const announcements = await CampusConnect.api(path);
        if (!announcements) {
            return;
        }
        feed.replaceChildren();
        if (!announcements.length) {
            const empty = document.createElement('p');
            empty.className = 'text-secondary';
            empty.textContent = currentProfile && !currentProfile.universityId
                ? 'Set your university to see announcements.'
                : 'No announcements yet.';
            feed.appendChild(empty);
            return;
        }
        announcements.forEach((item) => feed.appendChild(announcementCard(item)));
    } catch (error) {
        CampusConnect.showAlert(pageAlert, error.message, 'danger');
    }
}

function announcementCard(item) {
    const card = document.createElement('article');
    card.className = 'card announcement' + (item.pinned ? ' pinned' : '');
    const body = document.createElement('div');
    body.className = 'card-body';

    const titleRow = document.createElement('div');
    titleRow.className = 'd-flex flex-wrap align-items-center gap-2 mb-2';
    const title = document.createElement('h2');
    title.className = 'h5 mb-0';
    title.textContent = item.title;
    titleRow.appendChild(title);
    if (item.pinned) {
        const badge = document.createElement('span');
        badge.className = 'badge text-bg-success';
        badge.textContent = 'Pinned';
        titleRow.appendChild(badge);
    }

    const text = document.createElement('p');
    text.className = 'mb-2';
    text.textContent = item.body;

    const meta = document.createElement('p');
    meta.className = 'small text-secondary mb-0';
    meta.textContent = 'Posted by ' + (item.authorName || 'someone') + ' · ' + formatWhen(item.createdAt);

    body.append(titleRow, text, meta);
    card.appendChild(body);
    return card;
}

async function postAnnouncement(event) {
    event.preventDefault();
    CampusConnect.hideAlert(pageAlert);
    const button = event.target.querySelector('button');
    button.disabled = true;
    try {
        const created = await CampusConnect.api('/api/announcements', {
            method: 'POST',
            body: {
                title: document.getElementById('title').value.trim(),
                body: document.getElementById('body').value.trim(),
                pinned: document.getElementById('pinned').checked
            }
        });
        if (!created) {
            return;
        }
        event.target.reset();
        CampusConnect.showAlert(pageAlert, 'Announcement posted.', 'success');
        await loadAnnouncements();
    } catch (error) {
        CampusConnect.showAlert(pageAlert, error.message, 'danger');
    } finally {
        button.disabled = false;
    }
}

function formatWhen(value) {
    if (!value) {
        return '';
    }
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) {
        return String(value);
    }
    return new Intl.DateTimeFormat(undefined, { dateStyle: 'medium', timeStyle: 'short' }).format(date);
}
}
