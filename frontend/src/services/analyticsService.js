import apiClient from "../api/axiosConfig";

const API_URL = "/v1/analytics";

/**
 * Fetches the local weekly productivity, habit, budget, and wellness insights.
 * @returns {Promise<AxiosResponse>} A promise that resolves to WeeklyInsightsDTO.
 */
const getWeeklyReview = () => {
  return apiClient.get(`${API_URL}/weekly-review`);
};

const analyticsService = {
  getWeeklyReview,
};

export default analyticsService;
