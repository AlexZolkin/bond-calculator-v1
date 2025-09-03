// src/BondDashboard.jsx
import React, {useState, useMemo} from 'react';
import {
    AreaChart,
    Area,
    BarChart,
    Bar,
    LineChart,
    Line,
    XAxis,
    YAxis,
    CartesianGrid,
    Tooltip,
    ResponsiveContainer
} from 'recharts';
import {DollarSign, TrendingUp, Calendar, Target, Send, Loader2, AlertCircle, ChevronDown, ChevronUp} from 'lucide-react';

const API_URL = 'https://bonds-calculator-bc-service-967046909957.europe-central2.run.app/bonds';

export default function BondDashboard() {
    const [bondRequest, setBondRequest] = useState({bondId: '', monthly: '', initial: ''});
    const [bondData, setBondData] = useState([]);
    const [summary, setSummary] = useState(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [bondInfo, setBondInfo] = useState(null);

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        setError('');

        try {
            const requestBody = {
                bondId: bondRequest.bondId,
                monthly: parseFloat(bondRequest.monthly),
                initial: parseFloat(bondRequest.initial),
            };

            const res = await fetch(API_URL, {
                method: 'POST', headers: {'Content-Type': 'application/json'}, body: JSON.stringify(requestBody),
            });

            if (!res.ok) throw new Error(`API Error: ${res.statusText}`);

            const result = await res.json();
            setBondData(result.bondActions || []);
            setSummary(result);
            setBondInfo(result.bond || null);
        } catch (err) {
            setError(err.message || 'Submission failed');
        } finally {
            setLoading(false);
        }
    };

    const formatCurrency = (val) => val != null ? `$${Number(val).toLocaleString(undefined, {minimumFractionDigits: 2})}` : '-';

    const stats = useMemo(() => {
        if (!summary || !bondInfo) return null;
        return {
            totalBonds: bondData[bondData.length - 1]?.currentBonds || 0,
            currentBalance: bondData[bondData.length - 1]?.currentBalance || 0,
            totalValue: summary.totalCapital,
            totalDividends: summary.totalDividendsPayed,
            totalInvested: summary.totalInvested
        };
    }, [summary, bondData, bondInfo]);

    const chartData = useMemo(() => {
        if (!bondInfo) return [];

        const price = bondInfo.bondBasePrice;
        const map = new Map();
        bondData.forEach(({date, currentBalance, currentBonds, operationType, operationAmount}) => {
            const key = new Date(date).toLocaleDateString();
            if (!map.has(key)) {
                map.set(key, {
                    date: key, value: 0, bonds: 0, balance: 0, inflow: 0, outflow: 0, dividends: 0,
                });
            }

            const point = map.get(key);
            point.bonds = currentBonds;
            point.balance = Number(currentBalance);
            point.value = currentBonds * price + Number(currentBalance);

            if (['MONTH_TICK', 'INITIAL_STATE'].includes(operationType)) {
                point.inflow += Number(operationAmount); // Investment
            }

            if (operationType === 'DIVIDEND_PAYMENT') {
                point.outflow += Number(operationAmount); // Dividend
                point.dividends += Number(operationAmount);
            }
        });

        return [...map.values()];
    }, [bondData, bondInfo]);

    // Define operation types colors
    const OPERATION_TYPE_STYLES = {
        BOND_PURCHASE: 'bg-blue-100 text-blue-800',
        INITIAL_STATE: 'bg-gray-100 text-gray-800',
        DIVIDEND_PAYMENT: 'bg-yellow-100 text-yellow-800', // add more types and colors as needed
    };

    const OPERATION_TYPE_LABELS = {
        BOND_PURCHASE: 'Bond Purchase', INITIAL_STATE: 'Initial State', DIVIDEND_PAYMENT: 'Dividend Payment',
    };

    const [filterType, setFilterType] = useState('ALL');
    const [sortConfig, setSortConfig] = useState({key: 'date', direction: 'desc'});

// Sorting handler
    const sortedFilteredData = useMemo(() => {
        let filtered = bondData;
        if (filterType !== 'ALL') {
            filtered = filtered.filter(item => item.operationType === filterType);
        }

        if (!sortConfig.key) return filtered;

        return [...filtered].sort((a, b) => {
            let aVal = a[sortConfig.key];
            let bVal = b[sortConfig.key];

            // Convert dates to comparable values
            if (sortConfig.key === 'date') {
                aVal = new Date(aVal);
                bVal = new Date(bVal);
            }
            if (typeof aVal === 'string') aVal = aVal.toLowerCase();
            if (typeof bVal === 'string') bVal = bVal.toLowerCase();

            if (aVal < bVal) return sortConfig.direction === 'asc' ? -1 : 1;
            if (aVal > bVal) return sortConfig.direction === 'asc' ? 1 : -1;
            return 0;
        });
    }, [bondData, filterType, sortConfig]);

    const requestSort = (key) => {
        let direction = 'asc';
        if (sortConfig.key === key && sortConfig.direction === 'asc') {
            direction = 'desc';
        }
        setSortConfig({key, direction});
    };

    return (<div className="p-6 max-w-7xl mx-auto bg-gradient-to-br from-slate-50 to-blue-50 min-h-screen">
            <h1 className="text-3xl font-bold mb-4 text-slate-800">Bond Investment Simulator</h1>

            {/* FORM */}
            <form
                onSubmit={handleSubmit}
                className="bg-white rounded-xl border border-slate-200 p-6 shadow-sm space-y-4 mb-10"
            >
                <div className="grid md:grid-cols-3 gap-4">
                    <input
                        type="text"
                        required
                        placeholder="Bond ID"
                        className="p-2 border border-slate-300 rounded-md"
                        value={bondRequest.bondId}
                        onChange={(e) => setBondRequest({...bondRequest, bondId: e.target.value})}
                    />
                    <input
                        type="number"
                        step="0.01"
                        required
                        placeholder="Monthly ($)"
                        className="p-2 border border-slate-300 rounded-md"
                        value={bondRequest.monthly}
                        onChange={(e) => setBondRequest({...bondRequest, monthly: e.target.value})}
                    />
                    <input
                        type="number"
                        step="0.01"
                        required
                        placeholder="Initial ($)"
                        className="p-2 border border-slate-300 rounded-md"
                        value={bondRequest.initial}
                        onChange={(e) => setBondRequest({...bondRequest, initial: e.target.value})}
                    />
                </div>

                <button
                    type="submit"
                    disabled={loading}
                    className="mt-2 inline-flex items-center gap-2 bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700"
                >
                    {loading ? <Loader2 className="animate-spin w-4 h-4"/> : <Send className="w-4 h-4"/>}
                    {loading ? 'Submitting...' : 'Submit'}
                </button>

                {error && (<div className="text-red-600 mt-2 flex items-center gap-2">
                        <AlertCircle className="w-4 h-4"/>
                        {error}
                    </div>)}
            </form>

            {bondInfo && (<div className="mb-10 bg-white border p-6 rounded-xl shadow-sm space-y-2">
                    <h2 className="text-lg font-semibold text-slate-800">Bond Details</h2>
                    <p><span className="font-medium">ID:</span> {bondInfo.bondId}</p>
                    <p><span className="font-medium">Name:</span> {bondInfo.bondName}</p>
                    <p><span className="font-medium">Interest Rate:</span> {(bondInfo.bondInterest * 100).toFixed(2)}%
                    </p>
                    <p><span className="font-medium">Base Price:</span> {formatCurrency(bondInfo.bondBasePrice)}</p>
                    <p><span className="font-medium">Term:</span> {bondInfo.termInYears} years</p>
                    <p><span className="font-medium">Payment Frequency:</span> {bondInfo.frequency} times/year</p>
                    <p><span
                        className="font-medium">Created On:</span> {new Date(bondInfo.creationDate).toLocaleDateString()}
                    </p>
                </div>)}

            {stats && (<>
                {/* STAT CARDS */}
                    <div className="grid md:grid-cols-3 lg:grid-cols-4 gap-6 mb-10">
                        {[{label: 'Total Bonds', value: stats.totalBonds, icon: <Target className="text-blue-600"/>}, {
                            label: 'Current Balance',
                            value: formatCurrency(stats.currentBalance),
                            icon: <DollarSign className="text-green-600"/>
                        }, {
                            label: 'Total Value',
                            value: formatCurrency(stats.totalValue),
                            icon: <TrendingUp className="text-purple-600"/>
                        }, {
                            label: 'Total Dividends',
                            value: formatCurrency(stats.totalDividends),
                            icon: <Calendar className="text-amber-600"/>
                        },].map(({label, value, icon}, idx) => (<div key={idx}
                                                                     className="bg-white p-5 rounded-xl border shadow-sm flex justify-between items-center">
                                <div>
                                    <p className="text-sm text-slate-600">{label}</p>
                                    <p className="text-xl font-bold text-slate-800">{value}</p>
                                </div>
                                <div className="bg-slate-100 p-3 rounded-lg">{icon}</div>
                            </div>))}
                    </div>

                {/* CHARTS */}
                    <div className="grid lg:grid-cols-2 gap-8 mb-10">
                        {/* Portfolio Value */}
                        <div className="bg-white p-6 border rounded-xl shadow-sm">
                            <h3 className="text-lg font-semibold mb-4">Portfolio Value Over Time</h3>
                            <ResponsiveContainer width="100%" height={300}>
                                <AreaChart data={chartData}>
                                    <defs>
                                        <linearGradient id="valueColor" x1="0" y1="0" x2="0" y2="1">
                                            <stop offset="5%" stopColor="#3b82f6" stopOpacity={0.8}/>
                                            <stop offset="95%" stopColor="#3b82f6" stopOpacity={0.1}/>
                                        </linearGradient>
                                    </defs>
                                    <CartesianGrid strokeDasharray="3 3"/>
                                    <XAxis dataKey="date"/>
                                    <YAxis/>
                                    <Tooltip formatter={(val) => formatCurrency(val)}/>
                                    <Area dataKey="value" stroke="#3b82f6" fill="url(#valueColor)"/>
                                </AreaChart>
                            </ResponsiveContainer>
                        </div>

                        {/* Bond Count Growth */}
                        <div className="bg-white p-6 border rounded-xl shadow-sm">
                            <h3 className="text-lg font-semibold mb-4">Bond Count Growth</h3>
                            <ResponsiveContainer width="100%" height={300}>
                                <LineChart data={chartData}>
                                    <CartesianGrid strokeDasharray="3 3"/>
                                    <XAxis dataKey="date"/>
                                    <YAxis/>
                                    <Tooltip/>
                                    <Line type="monotone" dataKey="bonds" stroke="#10b981" strokeWidth={3}/>
                                </LineChart>
                            </ResponsiveContainer>
                        </div>
                    </div>

                    <div className="grid lg:grid-cols-3 gap-8 mb-10">
                        {/* Investment vs Dividends */}
                        <div className="bg-white p-6 border rounded-xl shadow-sm lg:col-span-2">
                            <h3 className="text-lg font-semibold mb-4">Investment vs Dividends</h3>
                            <ResponsiveContainer width="100%" height={250}>
                                <BarChart data={chartData}>
                                    <CartesianGrid strokeDasharray="3 3"/>
                                    <XAxis dataKey="date"/>
                                    <YAxis/>
                                    <Tooltip formatter={(val) => formatCurrency(val)}/>
                                    <Bar dataKey="inflow" stackId="a" fill="#3b82f6" name="Investment"/>
                                    <Bar dataKey="outflow" stackId="a" fill="#f59e0b" name="Dividends"/>
                                </BarChart>
                            </ResponsiveContainer>
                        </div>
                    </div>

                {/* Capital & Dividends Over Time */}
                    <div className="bg-white p-6 border rounded-xl shadow-sm">
                        <h3 className="text-lg font-semibold mb-4">Capital & Dividends Over Time</h3>
                        <ResponsiveContainer width="100%" height={300}>
                            <LineChart data={chartData}>
                                <CartesianGrid strokeDasharray="3 3"/>
                                <XAxis dataKey="date"/>
                                <YAxis/>
                                <Tooltip formatter={(val) => formatCurrency(val)}/>
                                <Line type="monotone" dataKey="value" stroke="#3b82f6" name="Capital"/>
                                <Line type="monotone" dataKey="dividends" stroke="#f59e0b" name="Dividends"/>
                            </LineChart>
                        </ResponsiveContainer>
                    </div>

                    <div className="bg-white rounded-xl border border-slate-200 p-6 shadow-sm">
                        <h3 className="text-xl font-semibold mb-4">Bond Actions</h3>

                        {/* Filter */}
                        <div className="mb-4 flex items-center space-x-4">
                            <label htmlFor="filterType" className="font-medium text-slate-700">Filter by Type:</label>
                            <select
                                id="filterType"
                                value={filterType}
                                onChange={(e) => setFilterType(e.target.value)}
                                className="border rounded-md p-2 text-slate-700"
                            >
                                <option value="ALL">All</option>
                                {Object.entries(OPERATION_TYPE_LABELS).map(([key, label]) => (
                                    <option key={key} value={key}>{label}</option>))}
                            </select>
                        </div>

                        {/* Table */}
                        <div className="overflow-x-auto">
                            <table className="w-full table-auto border-collapse text-left text-sm text-slate-700">
                                <thead>
                                <tr>
                                    {[{label: 'Date', key: 'date'}, {
                                        label: 'Operation Type',
                                        key: 'operationType'
                                    }, {label: 'Amount', key: 'operationAmount'},].map(({label, key}) => (<th
                                            key={key}
                                            className="border-b border-slate-200 cursor-pointer select-none px-4 py-2"
                                            onClick={() => requestSort(key)}
                                        >
                                            <div className="flex items-center gap-1">
                                                {label}
                                                {sortConfig.key === key ? (sortConfig.direction === 'asc' ? (
                                                        <ChevronUp className="w-4 h-4"/>) : (
                                                        <ChevronDown className="w-4 h-4"/>)) : null}
                                            </div>
                                        </th>))}
                                    <th className="border-b border-slate-200 px-4 py-2">Current Bonds</th>
                                    <th className="border-b border-slate-200 px-4 py-2">Current Balance</th>
                                </tr>
                                </thead>

                                <tbody>
                                {sortedFilteredData.length === 0 ? (<tr>
                                        <td colSpan={6} className="text-center p-4 text-slate-500">No records found.
                                        </td>
                                    </tr>) : (sortedFilteredData.map((action, idx) => (<tr
                                            key={idx}
                                            className={idx % 2 === 0 ? 'bg-slate-50' : ''}
                                        >
                                            <td className="border-b border-slate-100 px-4 py-2">
                                                {new Date(action.date).toLocaleDateString()}
                                            </td>

                                            <td className="border-b border-slate-100 px-4 py-2">
                    <span
                        className={`inline-block px-2 py-1 rounded-md text-xs font-semibold ${OPERATION_TYPE_STYLES[action.operationType] || 'bg-gray-100 text-gray-800'}`}
                    >
                      {OPERATION_TYPE_LABELS[action.operationType] || action.operationType}
                    </span>
                                            </td>

                                            <td className="border-b border-slate-100 px-4 py-2">
                                                {formatCurrency(action.operationAmount)}
                                            </td>

                                            <td className="border-b border-slate-100 px-4 py-2">
                                                {action.currentBonds}
                                            </td>

                                            <td className="border-b border-slate-100 px-4 py-2">
                                                {formatCurrency(action.currentBalance)}
                                            </td>
                                            <td className="border-b border-slate-100 px-4 py-2">
                                                {action.operationDescription}
                                            </td>
                                        </tr>)))}
                                </tbody>
                            </table>
                        </div>
                    </div>

                </>)}
        </div>

    );
}
