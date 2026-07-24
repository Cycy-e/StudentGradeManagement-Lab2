package Interfaces;

import Exceptions.ReportExportException;


public interface Exportable {

    String exportTo(String filePath) throws ReportExportException;
}