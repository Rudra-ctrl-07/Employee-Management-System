const API_URL = '/api/employees';
let employees = [];

// DOM Elements
const employeeTableBody = document.getElementById('employee-table-body');
const employeeTable = document.getElementById('employee-table');
const loadingState = document.getElementById('loading-state');
const searchBar = document.getElementById('search-bar');

// Form Elements
const employeeForm = document.getElementById('employee-form');
const formTitle = document.getElementById('form-title');
const btnClear = document.getElementById('form-clear-btn');
const btnSubmit = document.getElementById('form-submit-btn');

// Form Inputs
const inputEmpId = document.getElementById('emp-id');
const inputEmpName = document.getElementById('emp-name');
const inputEmpEmail = document.getElementById('emp-email');
const inputEmpDept = document.getElementById('emp-department');
const inputEmpSalary = document.getElementById('emp-salary');

// Stats Elements
const statTotal = document.getElementById('stat-total');
const statAvgSalary = document.getElementById('stat-avg-salary');
const statTopDept = document.getElementById('stat-top-dept');

// Initialize Application
document.addEventListener('DOMContentLoaded', () => {
    fetchEmployees();
    setupEventListeners();
});

// Event Listeners Setup
function setupEventListeners() {
    // Form Submit
    employeeForm.addEventListener('submit', handleFormSubmit);
    
    // Search
    searchBar.addEventListener('input', handleSearch);
    
    // Clear/Cancel Form
    btnClear.addEventListener('click', resetForm);
}

// Fetch employees from API
async function fetchEmployees() {
    showLoader(true);
    try {
        const response = await fetch(API_URL);
        if (!response.ok) throw new Error('Failed to fetch employees');
        employees = await response.json();
        updateDashboard(employees);
    } catch (error) {
        console.error(error);
        showToast('Could not load employee records.', 'error');
    } finally {
        showLoader(false);
    }
}

// Update UI and stats dashboard
function updateDashboard(list) {
    // Render Table
    renderTable(list);
    
    // Calculate Stats
    const total = list.length;
    statTotal.textContent = total;
    
    if (total === 0) {
        statAvgSalary.textContent = '$0.00';
        statTopDept.textContent = 'N/A';
        return;
    }
    
    const totalSalary = list.reduce((sum, emp) => sum + (emp.salary || 0), 0);
    const avgSalary = totalSalary / total;
    statAvgSalary.textContent = new Intl.NumberFormat('en-US', {
        style: 'currency',
        currency: 'USD'
    }).format(avgSalary);
    
    // Calculate Top Department
    const deptCounts = {};
    list.forEach(emp => {
        const dept = emp.department || 'General';
        deptCounts[dept] = (deptCounts[dept] || 0) + 1;
    });
    
    let topDept = 'N/A';
    let maxCount = 0;
    for (const [dept, count] of Object.entries(deptCounts)) {
        if (count > maxCount) {
            maxCount = count;
            topDept = dept;
        }
    }
    statTopDept.textContent = topDept;
}

// Render the employee table
function renderTable(list) {
    employeeTableBody.innerHTML = '';
    
    if (list.length === 0) {
        employeeTable.style.display = 'none';
        return;
    }
    
    employeeTable.style.display = 'table';
    
    list.forEach(emp => {
        const tr = document.createElement('tr');
        
        tr.innerHTML = `
            <td><strong>${escapeHTML(emp.name)}</strong></td>
            <td>${escapeHTML(emp.email)}</td>
            <td>${escapeHTML(emp.department || 'General')}</td>
            <td>${new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(emp.salary || 0)}</td>
            <td>
                <button class="btn btn-sm" onclick="editEmployee(${emp.id})">Edit</button>
                <button class="btn btn-sm btn-danger" onclick="deleteEmployee(${emp.id})">Delete</button>
            </td>
        `;
        employeeTableBody.appendChild(tr);
    });
}

// Search filtration
function handleSearch(e) {
    const query = e.target.value.toLowerCase().trim();
    if (!query) {
        updateDashboard(employees);
        return;
    }
    
    const filtered = employees.filter(emp => 
        (emp.name && emp.name.toLowerCase().includes(query)) ||
        (emp.email && emp.email.toLowerCase().includes(query)) ||
        (emp.department && emp.department.toLowerCase().includes(query))
    );
    
    updateDashboard(filtered);
}

// Populate form for edit
window.editEmployee = function(id) {
    resetErrors();
    const emp = employees.find(e => e.id === id);
    if (emp) {
        formTitle.textContent = `Edit Employee (ID: ${emp.id})`;
        btnSubmit.textContent = 'Update Employee';
        inputEmpId.value = emp.id;
        inputEmpName.value = emp.name;
        inputEmpEmail.value = emp.email;
        inputEmpDept.value = emp.department || '';
        inputEmpSalary.value = emp.salary;
        
        // Scroll to form
        employeeForm.scrollIntoView({ behavior: 'smooth' });
    }
};

// Reset form back to create mode
function resetForm() {
    employeeForm.reset();
    inputEmpId.value = '';
    formTitle.textContent = 'Add New Employee';
    btnSubmit.textContent = 'Save Employee';
    resetErrors();
}

// Submit Form
async function handleFormSubmit(e) {
    e.preventDefault();
    resetErrors();
    
    let isValid = true;
    
    if (!inputEmpName.value.trim()) {
        showError('err-name', 'Name is required.');
        isValid = false;
    }
    
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!inputEmpEmail.value.trim() || !emailRegex.test(inputEmpEmail.value)) {
        showError('err-email', 'A valid email address is required.');
        isValid = false;
    }
    
    if (!inputEmpDept.value.trim()) {
        showError('err-department', 'Department is required.');
        isValid = false;
    }
    
    const salaryVal = parseFloat(inputEmpSalary.value);
    if (isNaN(salaryVal) || salaryVal <= 0) {
        showError('err-salary', 'Salary must be a positive number.');
        isValid = false;
    }
    
    if (!isValid) return;
    
    const empId = inputEmpId.value;
    const payload = {
        name: inputEmpName.value.trim(),
        email: inputEmpEmail.value.trim(),
        department: inputEmpDept.value.trim(),
        salary: salaryVal
    };
    
    try {
        let response;
        if (empId) {
            response = await fetch(`${API_URL}/${empId}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
        } else {
            response = await fetch(API_URL, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
        }
        
        const data = await response.json();
        
        if (response.ok) {
            showToast(empId ? 'Employee updated.' : 'Employee added.', 'success');
            resetForm();
            fetchEmployees();
        } else {
            if (data.fieldErrors) {
                for (const [field, message] of Object.entries(data.fieldErrors)) {
                    if (field === 'name') showError('err-name', message);
                    if (field === 'email') showError('err-email', message);
                    if (field === 'department') showError('err-department', message);
                    if (field === 'salary') showError('err-salary', message);
                }
            } else if (response.status === 409) {
                showError('err-email', data.message || 'This email is already in use.');
                showToast(data.message || 'Email already exists.', 'error');
            } else {
                showToast(data.message || 'An error occurred during save.', 'error');
            }
        }
    } catch (error) {
        console.error(error);
        showToast('Server connection failed.', 'error');
    }
}

// Delete employee
window.deleteEmployee = async function(id) {
    if (!confirm('Are you sure you want to delete this employee record?')) return;
    
    try {
        const response = await fetch(`${API_URL}/${id}`, {
            method: 'DELETE'
        });
        
        if (response.ok) {
            showToast('Employee deleted.', 'success');
            fetchEmployees();
        } else {
            const data = await response.json();
            showToast(data.message || 'Could not delete record.', 'error');
        }
    } catch (error) {
        console.error(error);
        showToast('Server connection failed.', 'error');
    }
};

// Helpers
function showLoader(show) {
    loadingState.style.display = show ? 'block' : 'none';
    if (show) {
        employeeTable.style.display = 'none';
    }
}

function showError(elementId, msg) {
    const el = document.getElementById(elementId);
    el.textContent = msg;
    el.style.display = 'block';
}

function resetErrors() {
    document.querySelectorAll('.error-msg').forEach(el => {
        el.style.display = 'none';
    });
}

function showToast(message, type = 'success') {
    const container = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = `toast ${type === 'error' ? 'toast-error' : 'toast-success'}`;
    toast.textContent = message;
    
    container.appendChild(toast);
    
    setTimeout(() => {
        toast.remove();
    }, 3000);
}

function escapeHTML(str) {
    if (!str) return '';
    return str.replace(/[&<>'"]/g, 
        tag => ({
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            "'": '&#39;',
            '"': '&quot;'
        }[tag] || tag)
    );
}
