package com.fisiofino.model;

public class MalaltiaPacient {
    private String dniPacient;
    private String nomPacient;
    private String cognomsPacient;
    private String snomedCode;
    private String nameDisease;
    private String status;
    private String treatment;

    public MalaltiaPacient() {}

    public String getDniPacient() { return dniPacient; }
    public void setDniPacient(String dniPacient) { this.dniPacient = dniPacient; }

    public String getNomPacient() { return nomPacient; }
    public void setNomPacient(String nomPacient) { this.nomPacient = nomPacient; }

    public String getCognomsPacient() { return cognomsPacient; }
    public void setCognomsPacient(String cognomsPacient) { this.cognomsPacient = cognomsPacient; }

    public String getSnomedCode() { return snomedCode; }
    public void setSnomedCode(String snomedCode) { this.snomedCode = snomedCode; }

    public String getNameDisease() { return nameDisease; }
    public void setNameDisease(String nameDisease) { this.nameDisease = nameDisease; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getTreatment() { return treatment; }
    public void setTreatment(String treatment) { this.treatment = treatment; }

    @Override
    public String toString() {
        return "Malaltia [SNOMED=" + snomedCode + ", Nom=" + nameDisease +
                ", Estat=" + status + ", Tractament=" + treatment + "]";
    }
}